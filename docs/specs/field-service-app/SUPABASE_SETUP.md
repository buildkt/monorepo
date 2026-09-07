# Supabase Setup Guide: Field Service App

This guide outlines the steps to configure Supabase for the Field Service App, including database schema, storage, and RLS policies.

---

## 1. Database Schema (SQL)

Run the following script in your Supabase SQL Editor to set up the core tables.

```sql
-- Profiles table for Users (Admins and Technicians)
create table profiles (
  id uuid references auth.users not null primary key,
  full_name text,
  role text check (role in ('admin', 'technician')) default 'technician',
  updated_at timestamp with time zone
);

-- Clients table
create table clients (
  id uuid default uuid_generate_v4() primary key,
  name text not null,
  contact_email text,
  phone text,
  created_at timestamp with time zone default now()
);

-- Locations table (Service sites)
create table locations (
  id uuid default uuid_generate_v4() primary key,
  client_id uuid references clients(id) on delete cascade,
  address text not null,
  latitude double precision,
  longitude double precision,
  created_at timestamp with time zone default now()
);

-- Jobs table
create table jobs (
  id uuid default uuid_generate_v4() primary key,
  title text not null,
  description text,
  status text check (status in ('scheduled', 'in_progress', 'draft', 'completed', 'cancelled')) default 'scheduled',
  technician_id uuid references profiles(id),
  location_id uuid references locations(id),
  scheduled_at timestamp with time zone,
  started_at timestamp with time zone,
  completed_at timestamp with time zone,
  notes text,
  created_at timestamp with time zone default now()
);

-- Checklist items
create table checklist_items (
  id uuid default uuid_generate_v4() primary key,
  job_id uuid references jobs(id) on delete cascade,
  description text not null,
  is_completed boolean default false,
  result_type text check (result_type in ('boolean', 'text', 'photo')),
  text_value text,
  photo_url text,
  created_at timestamp with time zone default now()
);

-- Job photos (general purpose)
create table job_photos (
  id uuid default uuid_generate_v4() primary key,
  job_id uuid references jobs(id) on delete cascade,
  remote_url text,
  thumbnail_url text,
  is_full_res_uploaded boolean default false,
  created_at timestamp with time zone default now()
);
```

---

## 2. Row Level Security (RLS)

Enable RLS on all tables and apply these policies:

### Jobs Table
- **Technicians:** Can `SELECT` and `UPDATE` jobs where `technician_id = auth.uid()`.
- **Admins:** Can `ALL` (Select, Insert, Update, Delete) on all jobs.

```sql
alter table jobs enable row level security;

create policy "Techs can view their own jobs"
on jobs for select
using (auth.uid() = technician_id);

create policy "Techs can update their own jobs"
on jobs for update
using (auth.uid() = technician_id);

create policy "Admins have full access"
on jobs for all
using (
  exists (
    select 1 from profiles
    where id = auth.uid() and role = 'admin'
  )
);
```

---

## 3. Storage Configuration

1.  Create a bucket named `job-photos`.
2.  Set the bucket to **Public** (or private with signed URLs).
3.  Add RLS policies for storage:
    - **Upload:** `authenticated` users can upload if they are assigned to the `job_id` (requires path parsing).
    - **Select:** `authenticated` users can view photos.

---

## 4. Realtime Synchronization

Enable **Realtime** for the `jobs` and `checklist_items` tables to ensure the Admin Dashboard and Technician App stay in sync without manual refreshes.

---

## 5. Client SDK Configuration

In the Android app (Data layer):
- Initialize `SupabaseClient` with `Url` and `AnonKey`.
- Use `postgrest` for CRUD.
- Use `storage` for photo uploads.
- Use `gotrue` for authentication.
