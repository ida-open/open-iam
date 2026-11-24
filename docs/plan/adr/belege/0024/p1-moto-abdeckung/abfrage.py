# Probe P1 zu ADR-0024: Abdeckung des Dienstes IAM in der Dokumentation von moto (Seite "iam", Version latest).
import re, urllib.request

URL = "https://docs.getmoto.org/en/latest/docs/services/iam.html"
OPS = """CreateUser GetUser UpdateUser DeleteUser ListUsers TagUser ListUserTags CreateGroup GetGroup UpdateGroup DeleteGroup
ListGroups AddUserToGroup RemoveUserFromGroup AttachUserPolicy DetachUserPolicy ListAttachedUserPolicies
AttachGroupPolicy DetachGroupPolicy ListAttachedGroupPolicies AttachRolePolicy DetachRolePolicy
ListAttachedRolePolicies GetRole ListRoles GetPolicy ListGroupsForUser ListEntitiesForPolicy""".split()

html = urllib.request.urlopen(urllib.request.Request(URL, headers={"User-Agent": "Mozilla/5.0"}), timeout=60).read()
body = re.sub(r"\s+", " ", re.sub(r"<[^>]+>", " ", html.decode("utf8", "replace")))
print("Seite:", URL, "(abgerufen am 2026-11-24)")
print("Operationen aus SPEC-206 Nr. 1, zuletzt die zwei Operationen, die der Connector nicht aufruft:")
for op in OPS:
    snake = re.sub(r"(?<!^)(?=[A-Z])", "_", op).lower()
    m = re.search(r"\[( |X)\] " + snake + r"( Pagination[^\[]*)?", body)
    mark = m.group(0).strip() if m else "nicht gefunden"
    print(f"  {op}: {mark}")
