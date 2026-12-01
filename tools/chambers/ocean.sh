#!/bin/bash
# ocean.sh <tag> [level-type] [seeds...]: self-test chamberocean on fresh worlds of each seed (Default unless a level
# type is given), one server run per seed. Logs in build/ocean-<tag>.log; maps in eclipse/chamberocean-<seed>-*.png.
# Trial chambers under the sea: no piece or encapsulate rock over a sea bed, nothing out of the sea.
cd "$(dirname "$0")/../.." || exit 1
tag=${1:-run}; type=${2:-DEFAULT}; shift 2 2>/dev/null
seeds=${*:-1013 1718 1144 2026}
P=eclipse/server.properties
OUT=build/ocean-$tag.log
mkdir -p build
cp $P build/server.properties.ocean.bak
rm -f $OUT
for seed in $seeds; do
  sed -i "s/^level-seed=.*/level-seed=$seed/; s/^level-name=.*/level-name=ocean$seed/; s/^level-type=.*/level-type=$type/" $P
  rm -rf eclipse/ocean$seed eclipse/crash-reports
  timeout 2400 ./gradlew --offline -PdeployDir= -PcoreDeployDir= runServer -Pselftest=chamberocean < /dev/null > build/ocean-$tag-$seed.gradle.log 2>&1
  echo "== seed $seed ($type)" >> $OUT
  grep -a "SELFTEST\|Exception" eclipse/logs/latest.log | grep -a -v "SELFTEST ok\|PASS " | head -60 >> $OUT
done
cp build/server.properties.ocean.bak $P
echo "OCEAN END" >> $OUT
