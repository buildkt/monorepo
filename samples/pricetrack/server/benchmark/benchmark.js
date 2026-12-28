// Load test of the PriceTrack API with the traffic the app makes. See README.md in this folder.
//
//   k6 run -e BASE_URL=… -e PASSWORD=… -e PHASE=signup benchmark.js     then seed.sql, then:
//   k6 run -e BASE_URL=… -e PASSWORD=… -e PROFILE=steady benchmark.js
import http from 'k6/http';
import { check, fail } from 'k6';
import { SharedArray } from 'k6/data';

const BASE = (__ENV.BASE_URL || 'http://localhost:8080').replace(/\/$/, '') + '/api/v1';
const PASSWORD = __ENV.PASSWORD;
const USERS = Number(__ENV.USERS || 50);
const RATE = Number(__ENV.RATE || 50);
const PROFILE = __ENV.PROFILE || 'smoke';

const users = new SharedArray('users', () => Array.from({ length: USERS }, (_, i) => `bench-${i}@example.com`));

// Requests per second over time
const PROFILES = {
  smoke: { executor: 'constant-arrival-rate', rate: 5, timeUnit: '1s', duration: '30s', preAllocatedVUs: 10 },
  steady: {
    executor: 'constant-arrival-rate',
    rate: RATE,
    timeUnit: '1s',
    duration: __ENV.DURATION || '10m',
    preAllocatedVUs: RATE,
    maxVUs: RATE * 10,
  },
  // To saturation: the highest step with p95 < 500 ms and < 1% errors is the server's capacity
  ramp: {
    executor: 'ramping-arrival-rate',
    startRate: RATE,
    timeUnit: '1s',
    preAllocatedVUs: 200,
    maxVUs: 2000,
    stages: Array.from({ length: 10 }, (_, i) => ({ target: RATE * (i + 1), duration: '1m' })),
  },
  spike: {
    executor: 'ramping-arrival-rate',
    startRate: RATE,
    timeUnit: '1s',
    preAllocatedVUs: 200,
    maxVUs: 2000,
    stages: [
      { target: RATE, duration: '1m' },
      { target: RATE * 10, duration: '10s' },
      { target: RATE * 10, duration: '1m' },
      { target: RATE, duration: '10s' },
      { target: RATE, duration: '1m' },
    ],
  },
};

const NAMES = ['refresh', 'products', 'search', 'changes', 'first_sync', 'push', 'create_price', 'image'];
const signup = __ENV.PHASE === 'signup';

export const options = signup
  ? { scenarios: { signup: { executor: 'shared-iterations', vus: 1, iterations: 1, exec: 'signUp' } } }
  : {
      // The JVM compiles hot code first: the warm-up isn't measured (its requests are tagged phase:warmup)
      scenarios: {
        warmup: {
          executor: 'constant-arrival-rate',
          rate: Math.min(RATE, 50),
          timeUnit: '1s',
          duration: PROFILE === 'smoke' ? '10s' : '1m',
          preAllocatedVUs: 50,
          exec: 'mixed',
          tags: { phase: 'warmup' },
        },
        load: {
          ...PROFILES[PROFILE],
          startTime: PROFILE === 'smoke' ? '10s' : '1m',
          exec: 'mixed',
          tags: { phase: 'load' },
        },
      },
      thresholds: {
        'http_req_failed{phase:load}': ['rate<0.01'],
        'http_req_duration{phase:load}': ['p(95)<500'],
        // Listed so the summary has each request's own numbers
        ...Object.fromEntries(NAMES.map((name) => [`http_req_duration{phase:load,name:${name}}`, ['max>=0']])),
      },
      summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)', 'max', 'count'],
    };

const json = { 'Content-Type': 'application/json' };

function params(name, token, headers = json) {
  return { headers: token ? { ...headers, Authorization: `Bearer ${token}` } : headers, tags: { name } };
}

export function signUp() {
  users.forEach((email) => {
    const response = http.post(`${BASE}/auth/signup`, JSON.stringify({ email, password: PASSWORD }), params('signup'));
    check(response, { 'signed up': (r) => r.status < 300 });
  });
}

export function setup() {
  if (!PASSWORD) fail('Set PASSWORD, for the benchmark accounts');
  if (signup) return {};
  const sessions = users.map((email) => {
    const response = http.post(`${BASE}/auth/login`, JSON.stringify({ email, password: PASSWORD }), params('login'));
    if (response.status !== 200) fail(`Login failed with ${response.status}: ${response.body}`);
    return response.json();
  });
  const token = sessions[0].accessToken;
  const changes = http.get(`${BASE}/sync/changes`, params('setup', token)).json();
  const supermarkets = http.get(`${BASE}/supermarkets`, params('setup', token)).json();
  let cursor = '';
  for (let more = true; more; ) {
    const page = http.get(`${BASE}/sync/changes?since=${cursor}`, params('setup', token)).json();
    cursor = page.nextCursor;
    more = page.hasMore;
  }
  return {
    tokens: sessions.map((session) => session.accessToken),
    cursor,
    productIds: changes.products.map((product) => product.id),
    supermarketIds: supermarkets.map((supermarket) => supermarket.id),
  };
}

// Each virtual user continues where its last pull ended, like a device
let cursor;

const pick = (list) => list[Math.floor(Math.random() * list.length)];

function uuid() {
  return 'xxxxxxxx-xxxx-4xxx-8xxx-xxxxxxxxxxxx'.replace(/x/g, () => Math.floor(Math.random() * 16).toString(16));
}

function price(data) {
  return {
    productId: pick(data.productIds),
    supermarketId: pick(data.supermarketIds),
    amountCents: Math.floor(Math.random() * 2000),
    recordedAtMillis: Date.now(),
  };
}

// 200 KB that start like a JPEG
const image = new Uint8Array(200 * 1024).fill(7);
image.set([0xff, 0xd8, 0xff, 0xe0]);

const ACTIONS = {
  // Pulling what changed since the last sync: by far the most common request
  changes: (token, data) => {
    const response = http.get(`${BASE}/sync/changes?since=${cursor ?? data.cursor}`, params('changes', token));
    if (response.status === 200) cursor = response.json('nextCursor');
    return response;
  },
  push: (token, data) => {
    const operations = Array.from({ length: 50 }, () => ({
      entity: 'PRICE',
      id: uuid(),
      updatedAtMillis: Date.now(),
      price: price(data),
    }));
    return http.post(`${BASE}/sync/push`, JSON.stringify({ operations }), params('push', token));
  },
  first_sync: (token) => http.get(`${BASE}/sync/changes`, params('first_sync', token)),
  products: (token) =>
    http.get(`${BASE}/products?offset=${Math.floor(Math.random() * 400) * 20}&limit=20`, params('products', token)),
  search: (token) =>
    http.get(`${BASE}/products?limit=20&query=${pick(['milk', 'coff', 'brand 12', 'pasta 4'])}`, params('search', token)),
  create_price: (token, data) =>
    http.put(`${BASE}/prices/${uuid()}`, JSON.stringify(price(data)), params('create_price', token)),
  image: (token) =>
    http.put(`${BASE}/images/products/${uuid()}`, image.buffer, params('image', token, { 'Content-Type': 'image/jpeg' })),
  // A login hashes a password, slow on purpose; a refresh is what the app does every few minutes instead
  refresh: () => {
    const email = pick(users);
    const login = http.post(`${BASE}/auth/login`, JSON.stringify({ email, password: PASSWORD }), params('login'));
    return http.post(
      `${BASE}/auth/refresh`,
      JSON.stringify({ refreshToken: login.json('refreshToken') }),
      params('refresh'),
    );
  },
};

// Of 100 actions
const MIX = { changes: 55, push: 10, first_sync: 5, products: 10, search: 10, create_price: 5, image: 3, refresh: 2 };
const deck = Object.entries(MIX).flatMap(([name, share]) => Array(share).fill(name));

export function mixed(data) {
  const response = ACTIONS[pick(deck)](pick(data.tokens), data);
  check(response, { 'status is 2xx': (r) => r.status >= 200 && r.status < 300 });
}

export function handleSummary(data) {
  if (signup) return {};
  const value = (metric, stat) => data.metrics[metric]?.values?.[stat];
  const ms = (number) => (number === undefined ? '-' : number.toFixed(1));
  const row = (name, metric) =>
    `| ${name} | ${value(metric, 'count') ?? 0} | ${ms(value(metric, 'med'))} | ${ms(value(metric, 'p(95)'))} | ${ms(
      value(metric, 'p(99)'),
    )} |`;
  const lines = [
    `Profile ${PROFILE}, ${RATE} actions/s, ${USERS} users.`,
    `Failed: ${((value('http_req_failed{phase:load}', 'rate') || 0) * 100).toFixed(2)}%,`,
    `dropped: ${value('dropped_iterations', 'count') || 0}`,
    '',
    '| Request | Count | p50 ms | p95 ms | p99 ms |',
    '|---|---:|---:|---:|---:|',
    row('all', 'http_req_duration{phase:load}'),
    ...NAMES.map((name) => row(name, `http_req_duration{phase:load,name:${name}}`)),
    '',
  ].join('\n');
  return { stdout: `\n${lines}\n`, 'summary.md': lines, 'summary.json': JSON.stringify(data, null, 2) };
}
