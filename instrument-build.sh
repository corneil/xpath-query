#!/bin/bash
./gradlew clean nativeCompile -PpgoInstrument
./gradlew instrumentNative
./gradlew nativeCompile