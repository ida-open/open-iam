#!/usr/bin/env bash
set -euo pipefail
mkdir -p /srv/tls
cd /srv/tls
openssl req -x509 -newkey rsa:3072 -nodes -days 2 -subj '/CN=zp-test-ca' -keyout ca.key -out ca.pem 2>/dev/null
openssl req -newkey rsa:3072 -nodes -subj '/CN=dc1.zp.test' -keyout key.pem -out req.pem 2>/dev/null
printf 'subjectAltName=DNS:dc1.zp.test\nextendedKeyUsage=serverAuth\n' > ext
openssl x509 -req -in req.pem -CA ca.pem -CAkey ca.key -CAcreateserial -days 2 -extfile ext -out cert.pem 2>/dev/null
chmod 600 key.pem ca.key
CONF=/usr/local/samba/etc/smb.conf
rm -f "$CONF"
samba-tool domain provision --realm=ZP.TEST --domain=ZP --server-role=dc --dns-backend=SAMBA_INTERNAL \
  --adminpass="$PW_ADMIN" --option='vfs objects = dfs_samba4 acl_xattr xattr_tdb' \
  --option='xattr_tdb:file = /srv/xattr.tdb' >/srv/provision.log 2>&1 || { tail -20 /srv/provision.log; exit 1; }
sed -i '/^\[global\]/a\	tls enabled = yes\n\ttls keyfile = /srv/tls/key.pem\n\ttls certfile = /srv/tls/cert.pem\n\ttls cafile = /srv/tls/ca.pem' "$CONF"
samba -i -M single >/srv/samba.log 2>&1 &
for _ in $(seq 90); do
  if (exec 3<>/dev/tcp/127.0.0.1/636) 2>/dev/null; then break; fi
  sleep 1
done
sleep 3
touch /srv/ready
wait
