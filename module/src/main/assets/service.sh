#!/system/bin/sh
MODDIR=${0%/*}

until [ "$(getprop sys.boot_completed)" = "1" ]; do
    sleep 5
done

PACKAGE_NAME="com.android.credentialmanager"

if [ -d "/system/priv-app/CredentialManager" ] && pm list packages | grep -q "$PACKAGE_NAME"; then
    pm install -r "/system/priv-app/CredentialManager/CredentialManager.apk" &
fi
