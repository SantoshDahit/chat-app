#!/bin/bash

# Set Java 21 for the application
export JAVA_HOME=/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home

# Run the application
./gradlew bootRun
