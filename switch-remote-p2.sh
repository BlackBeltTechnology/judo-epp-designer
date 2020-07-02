#!/bin/sh
mvn validate -Dtycho.mode=maven -P update-target-versions -f designer-targetdefinition/pom.xml
