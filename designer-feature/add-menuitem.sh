#!/bin/bash
#
# Resolve the location of the Judo Eclipse installation.
# This includes resolving any symlinks.
PRG=$0
while [ -h "$PRG" ]; do
    ls=`ls -ld "$PRG"`
    link=`expr "$ls" : '^.*-> \(.*\)$' 2>/dev/null`
    if expr "$link" : '^/' 2> /dev/null >/dev/null; then
        PRG="$link"
    else
        PRG="`dirname "$PRG"`/$link"
    fi
done

JUDO_ECLIPSE_BIN=`dirname "$PRG"`

#  Pathing lombok to be on absolute path.
sed -i -e "s/\-javaagent\:lombok\.jar/\-javaagent:$(echo $JUDO_ECLIPSE_BIN | sed -e 's/\\/\\\\/g; s/\//\\\//g; s/&/\\\&/g')\/lombok.jar/g" $JUDO_ECLIPSE_BIN/judo-designer.ini

# absolutize dir
oldpwd=`pwd`
cd "${JUDO_ECLIPSE_BIN}"
JUDO_ECLIPSE_BIN=`pwd`
cd "${oldpwd}"

TMP_DIR=`mktemp --directory`
DESKTOP_FILE=$TMP_DIR/judo-designer.desktop
cat << EOF > $DESKTOP_FILE
[Desktop Entry]
Version=1.0
Encoding=UTF-8
Name=Judo Designer
Keywords=judo, designer, uml, modeler
Comment=Judo  Eclipse EPP Designer
Type=Application
Categories=Development;IDE
Terminal=false
Exec="$JUDO_ECLIPSE_BIN/judo-designer" %u
Icon=$JUDO_ECLIPSE_BIN/icon.xpm
EOF

# seems necessary to refresh immediately:
chmod 644 $DESKTOP_FILE

xdg-desktop-menu install $DESKTOP_FILE

rm $DESKTOP_FILE
rm -R $TMP_DIR
