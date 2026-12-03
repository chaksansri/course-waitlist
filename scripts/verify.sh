#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
mkdir -p target/standalone/main target/standalone/test
find src/main/java -name '*.java' > target/standalone/sources.txt
javac --release 21 -Xlint:all -d target/standalone/main @target/standalone/sources.txt
javac --release 21 -Xlint:all -cp target/standalone/main -d target/standalone/test src/test/java/com/courseregistration/VerificationSuite.java
java -cp target/standalone/main:target/standalone/test com.courseregistration.VerificationSuite
