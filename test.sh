#!/bin/sh
# Builds SDAMS, then runs tools/RuleChecks on a copy of the sample data (data/ is not changed).
cd "$(dirname "$0")" || exit 1
./build.sh || exit 1
javac --release 17 -encoding UTF-8 -cp bin -d bin tools/RuleChecks.java tools/WorkflowChecks.java tools/ClassRuleChecks.java tools/OnlinePaymentChecks.java || exit 1
java -cp bin RuleChecks
