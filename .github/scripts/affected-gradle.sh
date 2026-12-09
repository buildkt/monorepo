#!/usr/bin/env bash
# Runs Gradle tasks only in the modules a pull request affects.
#
#   AFFECTED="<the affected job's output>" .github/scripts/affected-gradle.sh <task>... [-- <gradle option>...]
#
# AFFECTED is what `./gradlew affectedModules` wrote, on one line:
#   - "ALL" (the build itself changed, or this isn't a pull request): runs the tasks in every module, as `./gradlew <task>...`;
#   - module paths separated by spaces: runs `:<module>:<task>` for each module and task;
#   - empty (only files outside every module changed, such as docs): runs nothing.
set -euo pipefail

tasks=()
while [[ $# -gt 0 && "$1" != "--" ]]; do
  tasks+=("$1")
  shift
done
[[ "${1:-}" == "--" ]] && shift
options=("$@")

# Unset (run outside CI) means every module; empty means none
affected="${AFFECTED-ALL}"

if [[ "$affected" == "ALL" ]]; then
  echo "Running ${tasks[*]} in every module"
  exec ./gradlew "${tasks[@]}" "${options[@]}"
fi

if [[ -z "${affected// /}" ]]; then
  echo "No module is affected; skipping ${tasks[*]}"
  exit 0
fi

paths=()
for module in $affected; do
  for task in "${tasks[@]}"; do
    paths+=("$module:$task")
  done
done
echo "Running ${tasks[*]} in: $affected"
exec ./gradlew "${paths[@]}" "${options[@]}"
