#!/usr/bin/env bash
set -euo pipefail

launcher_repo=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)
admin_repo=$(cd "${1:?Geef het pad naar de uitgecheckte SeniorenBeheerder-repository.}" && pwd)

if [[ -n $(git -C "$launcher_repo" status --porcelain -- app protocol scripts) ||
      -n $(git -C "$admin_repo" status --porcelain -- app) ]]; then
    echo "Commit de geteste code en protocolfixtures om de resultaten aan Git-revisies te koppelen." >&2
    exit 1
fi

python3 "$launcher_repo/scripts/check_ecosystem_contract.py" "$admin_repo"

(cd "$launcher_repo" && ./gradlew "${@:2}" :app:assembleDebug :app:testDebugUnitTest)
(cd "$admin_repo" && ./gradlew "${@:2}" :app:assembleDebug :app:testDebugUnitTest \
    "-PecosystemReplyFixtures=$launcher_repo/protocol/legacy-replies.tsv")

python3 "$launcher_repo/scripts/check_ecosystem_contract.py" "$admin_repo" --manifests
