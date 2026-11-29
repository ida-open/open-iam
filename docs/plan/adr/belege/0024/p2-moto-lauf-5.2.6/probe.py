"""Messprobe gegen moto (Nachbildung). Jede Ausgabezeile ist eine Aussage ueber moto bzw. (Praefix BM) ueber das
botocore-Dienstmodell, nie ueber AWS."""
import json, os, secrets, sys, urllib.request

import boto3, botocore, moto
from botocore import UNSIGNED
from botocore.config import Config
from botocore.exceptions import ClientError

URL = sys.argv[1]
ACCOUNT = "123456789012"
REGION = "us-east-1"
AK, SK = os.environ["DUMMY_AK"], os.environ["DUMMY_SK"]


def client(service, ak=AK, sk=SK, token=None, **kw):
    cfg = Config(retries={"max_attempts": 1}, **kw)
    return boto3.client(service, endpoint_url=URL, region_name=REGION, aws_access_key_id=ak,
                        aws_secret_access_key=sk, aws_session_token=token, config=cfg)


def out(case, text):
    print(f"{case} | {text}", flush=True)


def call(fn, **kw):
    try:
        return "OK", fn(**kw)
    except ClientError as e:
        st = e.response.get("ResponseMetadata", {}).get("HTTPStatusCode")
        return f"{e.response['Error'].get('Code')}/{st}", e.response["Error"].get("Message", "")[:130]
    except Exception as e:
        return type(e).__name__, str(e).replace("\n", " ")[:170]


def short(code, res):
    return code if code == "OK" else f"{code} {res}"


iam, ids, sso, sts = client("iam"), client("identitystore"), client("sso-admin"), client("sts")
DOC = json.dumps({"Version": "2012-10-17", "Statement": [{"Effect": "Allow", "Action": "s3:ListAllMyBuckets", "Resource": "*"}]})
TRUST = json.dumps({"Version": "2012-10-17", "Statement": [{"Effect": "Allow", "Principal": {"Service": "ec2.amazonaws.com"}, "Action": "sts:AssumeRole"}]})


def policy(name, doc=DOC):
    return iam.create_policy(PolicyName=name, PolicyDocument=doc)["Policy"]


def coverage():
    out("V", f"moto={moto.__version__} boto3={boto3.__version__} botocore={botocore.__version__}")
    p = policy("cov-pol")["Arn"]
    iam.create_role(RoleName="cov-role", AssumeRolePolicyDocument=TRUST)
    steps = [
        ("CreateUser", iam.create_user, dict(UserName="cov-u")),
        ("GetUser", iam.get_user, dict(UserName="cov-u")),
        ("UpdateUser", iam.update_user, dict(UserName="cov-u", NewPath="/x/")),
        ("ListUsers", iam.list_users, {}),
        ("TagUser", iam.tag_user, dict(UserName="cov-u", Tags=[{"Key": "externalId", "Value": "e1"}])),
        ("ListUserTags", iam.list_user_tags, dict(UserName="cov-u")),
        ("CreateGroup", iam.create_group, dict(GroupName="cov-g")),
        ("GetGroup", iam.get_group, dict(GroupName="cov-g")),
        ("UpdateGroup", iam.update_group, dict(GroupName="cov-g", NewPath="/x/")),
        ("ListGroups", iam.list_groups, {}),
        ("AddUserToGroup", iam.add_user_to_group, dict(GroupName="cov-g", UserName="cov-u")),
        ("RemoveUserFromGroup", iam.remove_user_from_group, dict(GroupName="cov-g", UserName="cov-u")),
    ]
    for kind, key, name in (("User", "UserName", "cov-u"), ("Group", "GroupName", "cov-g"), ("Role", "RoleName", "cov-role")):
        low = kind.lower()
        steps += [
            (f"Attach{kind}Policy", getattr(iam, f"attach_{low}_policy"), {key: name, "PolicyArn": p}),
            (f"ListAttached{kind}Policies", getattr(iam, f"list_attached_{low}_policies"), {key: name}),
            (f"Detach{kind}Policy", getattr(iam, f"detach_{low}_policy"), {key: name, "PolicyArn": p}),
        ]
    steps += [("GetRole", iam.get_role, dict(RoleName="cov-role")), ("ListRoles", iam.list_roles, {}),
              ("GetPolicy", iam.get_policy, dict(PolicyArn=p))]
    for name, fn, kw in steps:
        out("O-iam", f"{name}: {short(*call(fn, **kw))}")
    iam.add_user_to_group(GroupName="cov-g", UserName="cov-u")
    iam.attach_user_policy(UserName="cov-u", PolicyArn=p)
    for name, fn, kw, key in (("ListGroupsForUser", iam.list_groups_for_user, dict(UserName="cov-u"), "Groups"),
                              ("ListEntitiesForPolicy", iam.list_entities_for_policy, dict(PolicyArn=p), "PolicyUsers")):
        c, r = call(fn, **kw)
        out("O-iam-nicht-genutzt", f"{name}: {c} {[x.get('GroupName') or x.get('UserName') for x in r[key]] if c == 'OK' else r}")

    inst = sso.list_instances()["Instances"][0]
    iarn, sid = inst["InstanceArn"], inst["IdentityStoreId"]
    out("O-ic", f"ListInstances (Fixture): identityStoreId={sid}")
    ps = sso.create_permission_set(Name="cov-ps", InstanceArn=iarn)["PermissionSet"]["PermissionSetArn"]
    name = {"GivenName": "G", "FamilyName": "F"}
    c, r = call(ids.create_user, IdentityStoreId=sid, UserName="cov-icu", DisplayName="d", Name=name)
    out("O-ic", f"CreateUser: {short(c, r)}")
    uid = r["UserId"]
    c, r = call(ids.create_group, IdentityStoreId=sid, DisplayName="cov-icg")
    out("O-ic", f"CreateGroup: {short(c, r)}")
    gid = r["GroupId"]
    c, r = call(ids.create_group_membership, IdentityStoreId=sid, GroupId=gid, MemberId={"UserId": uid})
    out("O-ic", f"CreateGroupMembership: {short(c, r)}")
    mid = r["MembershipId"]
    ops = [
        ("UpdateUser", ids.update_user, dict(IdentityStoreId=sid, UserId=uid, Operations=[{"AttributePath": "displayName", "AttributeValue": "x"}])),
        ("UpdateGroup", ids.update_group, dict(IdentityStoreId=sid, GroupId=gid, Operations=[{"AttributePath": "description", "AttributeValue": "x"}])),
        ("ListUsers", ids.list_users, dict(IdentityStoreId=sid)),
        ("ListGroups", ids.list_groups, dict(IdentityStoreId=sid)),
        ("GetUserId(ExternalId)", ids.get_user_id, dict(IdentityStoreId=sid, AlternateIdentifier={"ExternalId": {"Issuer": "iss", "Id": "e1"}})),
        ("GetGroupId(ExternalId)", ids.get_group_id, dict(IdentityStoreId=sid, AlternateIdentifier={"ExternalId": {"Issuer": "iss", "Id": "e1"}})),
        ("GetUserId(UniqueAttribute userName, Gegenprobe)", ids.get_user_id, dict(IdentityStoreId=sid, AlternateIdentifier={"UniqueAttribute": {"AttributePath": "userName", "AttributeValue": "cov-icu"}})),
        ("GetGroupId(UniqueAttribute displayName, Gegenprobe)", ids.get_group_id, dict(IdentityStoreId=sid, AlternateIdentifier={"UniqueAttribute": {"AttributePath": "displayName", "AttributeValue": "cov-icg"}})),
        ("ListGroupMemberships", ids.list_group_memberships, dict(IdentityStoreId=sid, GroupId=gid)),
        ("DeleteGroupMembership", ids.delete_group_membership, dict(IdentityStoreId=sid, MembershipId=mid)),
    ]
    for n, fn, kw in ops:
        c, r = call(fn, **kw)
        extra = ""
        if c == "OK" and n.startswith("Get"):
            extra = f" trifft angelegtes Objekt={r.get('UserId', r.get('GroupId')) in (uid, gid)}"
        out("O-ic", f"{n}: {short(c, r)}{extra}")
    a = dict(InstanceArn=iarn, TargetId=ACCOUNT, TargetType="AWS_ACCOUNT", PermissionSetArn=ps, PrincipalType="USER", PrincipalId=uid)
    c, r = call(sso.create_account_assignment, **a)
    st = r["AccountAssignmentCreationStatus"] if c == "OK" else {}
    out("O-sso", f"CreateAccountAssignment: {c} Status={st.get('Status')} RequestId vorhanden={'RequestId' in st}")
    c2, r2 = call(sso.describe_account_assignment_creation_status, InstanceArn=iarn, AccountAssignmentCreationRequestId=st.get("RequestId", "x" * 36))
    out("O-sso", f"DescribeAccountAssignmentCreationStatus: {c2} {r2['AccountAssignmentCreationStatus'].get('Status') if c2 == 'OK' else r2}")
    c2, r2 = call(sso.describe_account_assignment_creation_status, InstanceArn=iarn, AccountAssignmentCreationRequestId="00000000-0000-0000-0000-000000000000")
    out("O-sso-gegenprobe", f"DescribeAccountAssignmentCreationStatus nie vergebene RequestId: {c2} {json.dumps(r2['AccountAssignmentCreationStatus'], default=str)[:120] if c2 == 'OK' else r2}")
    c, r = call(sso.list_account_assignments, InstanceArn=iarn, AccountId=ACCOUNT, PermissionSetArn=ps)
    out("O-sso", f"ListAccountAssignments: {c} n={len(r['AccountAssignments']) if c == 'OK' else r}")
    c, r = call(sso.delete_account_assignment, **a)
    st = r["AccountAssignmentDeletionStatus"] if c == "OK" else {}
    out("O-sso", f"DeleteAccountAssignment: {c} Status={st.get('Status')} RequestId vorhanden={'RequestId' in st}")
    c2, r2 = call(sso.describe_account_assignment_deletion_status, InstanceArn=iarn, AccountAssignmentDeletionRequestId=st.get("RequestId", "x" * 36))
    out("O-sso", f"DescribeAccountAssignmentDeletionStatus: {c2} {r2['AccountAssignmentDeletionStatus'].get('Status') if c2 == 'OK' else r2}")
    for n, fn, kw in (("ListPermissionSets", sso.list_permission_sets, dict(InstanceArn=iarn)),
                      ("DescribePermissionSet", sso.describe_permission_set, dict(InstanceArn=iarn, PermissionSetArn=ps))):
        out("O-sso", f"{n}: {short(*call(fn, **kw))}")
    return iarn, sid, ps


def recreate(iarn, sid, ps):
    kinds = (
        ("user", iam.create_user, iam.delete_user, lambda n: dict(UserName=n), lambda r: r["User"]["UserId"], lambda r: r["User"]["Arn"], {}),
        ("group", iam.create_group, iam.delete_group, lambda n: dict(GroupName=n), lambda r: r["Group"]["GroupId"], lambda r: r["Group"]["Arn"], {}),
        ("role", iam.create_role, iam.delete_role, lambda n: dict(RoleName=n), lambda r: r["Role"]["RoleId"], lambda r: r["Role"]["Arn"], dict(AssumeRolePolicyDocument=TRUST)),
    )
    for kind, create, delete, key, getid, getarn, extra in kinds:
        r1 = create(**key("Re-" + kind), **extra)
        c, r = call(create, **key("Re-" + kind), **extra)
        out(f"R-{kind}-gegenprobe", f"zweite Anlage gleichen Namens ohne Loeschen: {c}")
        c, r = call(create, **key("re-" + kind), **extra)
        out(f"R-{kind}-gegenprobe", f"Anlage in anderer Schreibweise ohne Loeschen: {c}")
        if c == "OK":
            delete(**key("re-" + kind))
        delete(**key("Re-" + kind))
        r2 = create(**key("Re-" + kind), **extra)
        out(f"R-{kind}", f"Neuanlage nach Loeschen: neue Kennung={getid(r1) != getid(r2)} ({getid(r1)} -> {getid(r2)}); ARN gleich={getarn(r1) == getarn(r2)}")
        seen, dup = {getid(r1), getid(r2)}, 0
        for _ in range(30):
            delete(**key("Re-" + kind))
            i = getid(create(**key("Re-" + kind), **extra))
            dup += i in seen
            seen.add(i)
        out(f"R-{kind}", f"30 weitere Zyklen: wiederverwendete Kennungen={dup}")
    old = iam.create_user(UserName="byid")["User"]["UserId"]
    c, r = call(iam.get_user, UserName=old)
    out("R-user", f"GetUser mit UserId statt UserName (bestehender Benutzer): {c}")
    c, r = call(iam.get_user, UserName="byid")
    out("R-user-gegenprobe", f"GetUser mit UserName: {c} UserId passt={r['User']['UserId'] == old if c == 'OK' else r}")
    iam.update_user(UserName="byid", NewUserName="byid-renamed")
    out("R-user", f"UpdateUser NewUserName: UserId bleibt={iam.get_user(UserName='byid-renamed')['User']['UserId'] == old}; GetUser alter Name: {call(iam.get_user, UserName='byid')[0]}")
    g = iam.create_group(GroupName="ren-g")["Group"]["GroupId"]
    iam.update_group(GroupName="ren-g", NewGroupName="ren-g2")
    out("R-group", f"UpdateGroup NewGroupName: GroupId bleibt={iam.get_group(GroupName='ren-g2')['Group']['GroupId'] == g}; GetGroup alter Name: {call(iam.get_group, GroupName='ren-g')[0]}")
    p1 = policy("re-pol")
    iam.create_user(UserName="pol-holder")
    iam.attach_user_policy(UserName="pol-holder", PolicyArn=p1["Arn"])
    c, r = call(iam.delete_policy, PolicyArn=p1["Arn"])
    out("R-policy", f"DeletePolicy bei bestehender Anhaengung: {c}")
    if c != "OK":
        iam.detach_user_policy(UserName="pol-holder", PolicyArn=p1["Arn"])
        iam.delete_policy(PolicyArn=p1["Arn"])
    p2 = policy("re-pol", DOC.replace("s3:ListAllMyBuckets", "iam:*"))
    out("R-policy", f"Neuanlage anderer Inhalt, gleicher Name: ARN gleich={p1['Arn'] == p2['Arn']} PolicyId neu={p1['PolicyId'] != p2['PolicyId']}; GetPolicy alte ARN: {call(iam.get_policy, PolicyArn=p1['Arn'])[0]}")

    name = {"GivenName": "G", "FamilyName": "F"}
    mk_u = lambda n: ids.create_user(IdentityStoreId=sid, UserName=n, DisplayName=n, Name=name)["UserId"]
    mk_g = lambda n: ids.create_group(IdentityStoreId=sid, DisplayName=n)["GroupId"]
    u1 = mk_u("ic-re")
    out("R-ic-user-gegenprobe", f"zweite Anlage gleicher UserName: {call(mk_u, n='ic-re')[0]}")
    ids.delete_user(IdentityStoreId=sid, UserId=u1)
    u2 = mk_u("ic-re")
    out("R-ic-user", f"Neuanlage nach Loeschen: neue UserId={u1 != u2}; DescribeUser alte Id: {call(ids.describe_user, IdentityStoreId=sid, UserId=u1)[0]}; neue Id: {call(ids.describe_user, IdentityStoreId=sid, UserId=u2)[0]}")
    g1 = mk_g("ic-rg")
    c, r = call(mk_g, n="ic-rg")
    out("R-ic-group-gegenprobe", f"zweite Anlage gleicher DisplayName: {c}")
    if c == "OK":
        ids.delete_group(IdentityStoreId=sid, GroupId=r)
    ids.delete_group(IdentityStoreId=sid, GroupId=g1)
    g2 = mk_g("ic-rg")
    out("R-ic-group", f"Neuanlage nach Loeschen: neue GroupId={g1 != g2}; DescribeGroup alte Id: {call(ids.describe_group, IdentityStoreId=sid, GroupId=g1)[0]}")
    a = sso.create_permission_set(Name="re-ps", InstanceArn=iarn)["PermissionSet"]["PermissionSetArn"]
    c, _ = call(sso.create_permission_set, Name="re-ps", InstanceArn=iarn)
    out("R-ps-gegenprobe", f"zweites Permission Set gleichen Namens: {c}")
    sso.delete_permission_set(InstanceArn=iarn, PermissionSetArn=a)
    b = sso.create_permission_set(Name="re-ps", InstanceArn=iarn)["PermissionSet"]["PermissionSetArn"]
    out("R-ps", f"Permission Set neu: neue ARN={a != b}; DescribePermissionSet alte ARN: {call(sso.describe_permission_set, InstanceArn=iarn, PermissionSetArn=a)[0]}")


def leftovers(iarn, sid, ps):
    p = policy("left-pol")["Arn"]
    iam.create_user(UserName="lu")
    iam.create_group(GroupName="lg")
    iam.add_user_to_group(GroupName="lg", UserName="lu")
    iam.attach_user_policy(UserName="lu", PolicyArn=p)
    c, r = call(iam.delete_user, UserName="lu")
    out("L-user", f"DeleteUser mit Mitgliedschaft und angehaengter Policy: {short(c, r)}")
    if c == "OK":
        out("L-user", f"GetGroup nach DeleteUser: Mitglieder={[u['UserName'] for u in iam.get_group(GroupName='lg')['Users']]}")
        iam.create_user(UserName="lu")
        out("L-user", f"nach Neuanlage lu: Mitglieder={[(u['UserName'], u['UserId']) for u in iam.get_group(GroupName='lg')['Users']]} neue UserId={iam.get_user(UserName='lu')['User']['UserId']}")
        out("L-user", f"nach Neuanlage lu: ListGroupsForUser={[g['GroupName'] for g in iam.list_groups_for_user(UserName='lu')['Groups']]} ListAttachedUserPolicies={[x['PolicyName'] for x in iam.list_attached_user_policies(UserName='lu')['AttachedPolicies']]}")
    iam.create_user(UserName="lm")
    iam.add_user_to_group(GroupName="lg", UserName="lm")
    old = iam.get_user(UserName="lm")["User"]["UserId"]
    c, r = call(iam.delete_user, UserName="lm")
    out("L-user-nurGruppe", f"DeleteUser mit Gruppenmitgliedschaft ohne Policy: {short(c, r)}")
    if c == "OK":
        out("L-user-nurGruppe", f"GetGroup danach: lm enthalten={'lm' in [u['UserName'] for u in iam.get_group(GroupName='lg')['Users']]}")
        new = iam.create_user(UserName="lm")["User"]["UserId"]
        got = [(u["UserName"], u["UserId"]) for u in iam.get_group(GroupName="lg")["Users"] if u["UserName"] == "lm"]
        out("L-user-nurGruppe", f"nach Neuanlage lm (UserId {old} -> {new}): GetGroup fuehrt={got}; ListGroupsForUser={[g['GroupName'] for g in iam.list_groups_for_user(UserName='lm')['Groups']]}")
    iam.create_user(UserName="tagged", Tags=[{"Key": "marker", "Value": "m-1"}])
    out("L-marker", f"CreateUser mit Tags, ListUserTags={[(t['Key'], t['Value']) for t in iam.list_user_tags(UserName='tagged')['Tags']]}")
    iam.create_group(GroupName="lg2")
    iam.create_user(UserName="lu2")
    iam.add_user_to_group(GroupName="lg2", UserName="lu2")
    iam.attach_group_policy(GroupName="lg2", PolicyArn=p)
    c, r = call(iam.delete_group, GroupName="lg2")
    out("L-group", f"DeleteGroup mit Mitglied und Policy: {short(c, r)}")
    if c == "OK":
        iam.create_group(GroupName="lg2")
        out("L-group", f"nach Neuanlage lg2: Mitglieder={[u['UserName'] for u in iam.get_group(GroupName='lg2')['Users']]} Policies={[x['PolicyName'] for x in iam.list_attached_group_policies(GroupName='lg2')['AttachedPolicies']]} ListGroupsForUser(lu2)={[(g['GroupName'], g['GroupId'][:8]) for g in iam.list_groups_for_user(UserName='lu2')['Groups']]}")
    iam.create_role(RoleName="lr", AssumeRolePolicyDocument=TRUST)
    iam.attach_role_policy(RoleName="lr", PolicyArn=p)
    c, r = call(iam.delete_role, RoleName="lr")
    out("L-role", f"DeleteRole mit angehaengter Policy: {short(c, r)}")
    if c == "OK":
        iam.create_role(RoleName="lr", AssumeRolePolicyDocument=TRUST)
        out("L-role", f"nach Neuanlage lr: Policies={[x['PolicyName'] for x in iam.list_attached_role_policies(RoleName='lr')['AttachedPolicies']]}")

    name = {"GivenName": "G", "FamilyName": "F"}
    u = ids.create_user(IdentityStoreId=sid, UserName="ic-left", DisplayName="d", Name=name)["UserId"]
    g = ids.create_group(IdentityStoreId=sid, DisplayName="ic-left-g")["GroupId"]
    ids.create_group_membership(IdentityStoreId=sid, GroupId=g, MemberId={"UserId": u})
    a = dict(InstanceArn=iarn, TargetId=ACCOUNT, TargetType="AWS_ACCOUNT", PermissionSetArn=ps, PrincipalType="USER", PrincipalId=u)
    sso.create_account_assignment(**a)
    members = lambda: [m["MemberId"]["UserId"] for m in ids.list_group_memberships(IdentityStoreId=sid, GroupId=g)["GroupMemberships"]]
    assigned = lambda: [x["PrincipalId"] for x in sso.list_account_assignments(InstanceArn=iarn, AccountId=ACCOUNT, PermissionSetArn=ps)["AccountAssignments"]]
    out("L-ic", f"vorher: Mitglied={u in members()} Zuweisung={u in assigned()}")
    ids.delete_user(IdentityStoreId=sid, UserId=u)
    out("L-ic", f"nach DeleteUser: Mitgliedschaft mit alter Id bleibt={u in members()} Zuweisung mit alter Id bleibt={u in assigned()}")
    u2 = ids.create_user(IdentityStoreId=sid, UserName="ic-left", DisplayName="d", Name=name)["UserId"]
    out("L-ic", f"nach Neuanlage: neue Id Mitglied={u2 in members()} Zuweisung={u2 in assigned()}")
    c, r = call(sso.delete_account_assignment, **a)
    out("L-ic", f"DeleteAccountAssignment der verwaisten Zuweisung: {c}; danach vorhanden={u in assigned()}")


def semantics(iarn, sid, ps):
    p = policy("sem-pol")["Arn"]
    iam.create_user(UserName="su")
    iam.create_group(GroupName="sg")
    for n, fn, kw in (
        ("AddUserToGroup 1.", iam.add_user_to_group, dict(GroupName="sg", UserName="su")),
        ("AddUserToGroup 2. (schon Mitglied)", iam.add_user_to_group, dict(GroupName="sg", UserName="su")),
        ("AttachUserPolicy 1.", iam.attach_user_policy, dict(UserName="su", PolicyArn=p)),
        ("AttachUserPolicy 2.", iam.attach_user_policy, dict(UserName="su", PolicyArn=p)),
        ("AddUserToGroup unbekannter Benutzer", iam.add_user_to_group, dict(GroupName="sg", UserName="nobody")),
        ("AttachUserPolicy unbekannte Policy", iam.attach_user_policy, dict(UserName="su", PolicyArn=f"arn:aws:iam::{ACCOUNT}:policy/none")),
    ):
        out("S-iam", f"{n}: {call(fn, **kw)[0]}")
    out("S-iam", f"ListAttachedUserPolicies nach doppeltem Attach: n={len(iam.list_attached_user_policies(UserName='su')['AttachedPolicies'])}")
    out("S-iam", f"GetGroup nach doppeltem Add: Mitglieder={len(iam.get_group(GroupName='sg')['Users'])}")
    out("S-iam", f"RemoveUserFromGroup 1.: {call(iam.remove_user_from_group, GroupName='sg', UserName='su')[0]}; 2.: {call(iam.remove_user_from_group, GroupName='sg', UserName='su')[0]}")
    out("S-iam", f"DetachUserPolicy 1.: {call(iam.detach_user_policy, UserName='su', PolicyArn=p)[0]}; 2.: {call(iam.detach_user_policy, UserName='su', PolicyArn=p)[0]}")

    name = {"GivenName": "G", "FamilyName": "F"}
    u = ids.create_user(IdentityStoreId=sid, UserName="sem-u", DisplayName="d", Name=name, NickName="marker-1")["UserId"]
    g = ids.create_group(IdentityStoreId=sid, DisplayName="sem-g", Description="marker-2")["GroupId"]
    listed = [x for x in ids.list_users(IdentityStoreId=sid, Filters=[{"AttributePath": "UserName", "AttributeValue": "sem-u"}])["Users"]]
    out("S-ic", f"Kennzeichen: ListUsers(Filter UserName) n={len(listed)} NickName={listed[0].get('NickName') if listed else None} ExternalIds={listed[0].get('ExternalIds') if listed else None}")
    out("S-ic", f"Kennzeichen: DescribeGroup Description={ids.describe_group(IdentityStoreId=sid, GroupId=g).get('Description')}; ListGroups Description={[x.get('Description') for x in ids.list_groups(IdentityStoreId=sid)['Groups'] if x['GroupId'] == g]}")
    c1 = call(ids.create_group_membership, IdentityStoreId=sid, GroupId=g, MemberId={"UserId": u})[0]
    c2 = call(ids.create_group_membership, IdentityStoreId=sid, GroupId=g, MemberId={"UserId": u})[0]
    out("S-ic", f"CreateGroupMembership 1.: {c1}; 2.: {c2}")
    ms = ids.list_group_memberships(IdentityStoreId=sid, GroupId=g)["GroupMemberships"]
    out("S-ic", f"ListGroupMemberships nach zweimaligem Anlegen: Eintraege={len(ms)} verschiedene MembershipIds={len({m['MembershipId'] for m in ms})}")
    ghost = "d-0000000000-00000000-0000-0000-0000-000000000000"
    out("S-ic", f"CreateGroupMembership mit nie vergebener UserId: {call(ids.create_group_membership, IdentityStoreId=sid, GroupId=g, MemberId={'UserId': ghost})[0]}")
    a = dict(InstanceArn=iarn, TargetId=ACCOUNT, TargetType="AWS_ACCOUNT", PermissionSetArn=ps, PrincipalType="USER", PrincipalId=u)
    s1 = call(sso.create_account_assignment, **a)[0]
    s2 = call(sso.create_account_assignment, **a)[0]
    n = [x for x in sso.list_account_assignments(InstanceArn=iarn, AccountId=ACCOUNT, PermissionSetArn=ps)["AccountAssignments"] if x["PrincipalId"] == u]
    out("S-sso", f"CreateAccountAssignment 1.: {s1}; 2.: {s2}; gelistete Eintraege={len(n)}")
    c, r = call(sso.create_account_assignment, **dict(a, PrincipalId=ghost))
    out("S-sso", f"CreateAccountAssignment nie vergebene PrincipalId: {c} {r['AccountAssignmentCreationStatus']['Status'] if c == 'OK' else r}")
    c, r = call(sso.create_account_assignment, **dict(a, PermissionSetArn=ps[:-4] + "0000"))
    out("S-sso", f"CreateAccountAssignment nie angelegtes PermissionSet: {c} {r['AccountAssignmentCreationStatus']['Status'] if c == 'OK' else r}")
    c, r = call(sso.delete_account_assignment, **dict(a, PrincipalId=ghost.replace('0', '1')))
    out("S-sso", f"DeleteAccountAssignment nicht vorhandene Zuweisung: {c}")


def paging(iarn, sid, ps):
    p1, p2 = policy("pg-1")["Arn"], policy("pg-2")["Arn"]
    for n in ("pa", "pb", "pc"):
        iam.create_user(UserName="pg-" + n)
    iam.create_group(GroupName="pg-g1")
    iam.create_group(GroupName="pg-g2")
    for n in ("pa", "pb", "pc"):
        iam.add_user_to_group(GroupName="pg-g1", UserName="pg-" + n)
    for r in ("pg-r1", "pg-r2"):
        iam.create_role(RoleName=r, AssumeRolePolicyDocument=TRUST)
    for p in (p1, p2):
        iam.attach_user_policy(UserName="pg-pa", PolicyArn=p)
        iam.attach_group_policy(GroupName="pg-g1", PolicyArn=p)
        iam.attach_role_policy(RoleName="pg-r1", PolicyArn=p)
    iam.tag_user(UserName="pg-pa", Tags=[{"Key": "k1", "Value": "v"}, {"Key": "externalId", "Value": "e"}])
    for n, fn, kw, key in (
        ("ListUsers", iam.list_users, {}, "Users"), ("ListGroups", iam.list_groups, {}, "Groups"),
        ("ListRoles", iam.list_roles, {}, "Roles"), ("GetGroup", iam.get_group, dict(GroupName="pg-g1"), "Users"),
        ("ListUserTags", iam.list_user_tags, dict(UserName="pg-pa"), "Tags"),
        ("ListAttachedUserPolicies", iam.list_attached_user_policies, dict(UserName="pg-pa"), "AttachedPolicies"),
        ("ListAttachedGroupPolicies", iam.list_attached_group_policies, dict(GroupName="pg-g1"), "AttachedPolicies"),
        ("ListAttachedRolePolicies", iam.list_attached_role_policies, dict(RoleName="pg-r1"), "AttachedPolicies"),
    ):
        r = fn(MaxItems=1, **kw)
        out("G-iam", f"{n} MaxItems=1: geliefert={len(r[key])} IsTruncated={r.get('IsTruncated')} Marker={'ja' if r.get('Marker') else 'nein'}")
    lu = [u for u in iam.list_users()["Users"] if u["UserName"] == "pg-pa"][0]
    out("G-iam", f"ListUsers liefert Tags je Benutzer: {'Tags' in lu} {lu.get('Tags', '')}")
    out("G-iam", f"GetUser liefert Tags: {'Tags' in iam.get_user(UserName='pg-pa')['User']}")

    name = {"GivenName": "G", "FamilyName": "F"}
    us = [ids.create_user(IdentityStoreId=sid, UserName=f"pg-ic{i}", DisplayName="d", Name=name)["UserId"] for i in range(3)]
    g = ids.create_group(IdentityStoreId=sid, DisplayName="pg-icg")["GroupId"]
    ids.create_group(IdentityStoreId=sid, DisplayName="pg-icg2")
    for u in us:
        ids.create_group_membership(IdentityStoreId=sid, GroupId=g, MemberId={"UserId": u})
        sso.create_account_assignment(InstanceArn=iarn, TargetId=ACCOUNT, TargetType="AWS_ACCOUNT", PermissionSetArn=ps, PrincipalType="USER", PrincipalId=u)
    sso.create_permission_set(Name="pg-ps2", InstanceArn=iarn)
    for n, fn, kw, key in (
        ("identitystore ListUsers", ids.list_users, dict(IdentityStoreId=sid), "Users"),
        ("identitystore ListGroups", ids.list_groups, dict(IdentityStoreId=sid), "Groups"),
        ("identitystore ListGroupMemberships", ids.list_group_memberships, dict(IdentityStoreId=sid, GroupId=g), "GroupMemberships"),
        ("sso-admin ListPermissionSets", sso.list_permission_sets, dict(InstanceArn=iarn), "PermissionSets"),
        ("sso-admin ListAccountAssignments", sso.list_account_assignments, dict(InstanceArn=iarn, AccountId=ACCOUNT, PermissionSetArn=ps), "AccountAssignments"),
    ):
        r = fn(MaxResults=1, **kw)
        out("G-ic", f"{n} MaxResults=1: geliefert={len(r[key])} NextToken={'ja' if r.get('NextToken') else 'nein'}")


def set_auth(n):
    req = urllib.request.Request(URL + "/moto-api/reset-auth", data=str(n).encode(), method="POST",
                                 headers={"Content-Type": "text/plain"})
    with urllib.request.urlopen(req) as resp:
        return resp.status


def doc(*statements):
    return json.dumps({"Version": "2012-10-17", "Statement": list(statements)})


def rights(iarn, sid, ps):
    arn = lambda kind, n: f"arn:aws:iam::{ACCOUNT}:{kind}/{n}"
    allowed, other = policy("rt-allowed")["Arn"], policy("rt-other")["Arn"]
    for n in ("rt-target", "rt-foreign", "rt-victim", "rt-victim2", "rt-victim3"):
        iam.create_user(UserName=n)

    def identity(name, document, boundary=None):
        iam.create_user(UserName=name, **({"PermissionsBoundary": boundary} if boundary else {}))
        iam.attach_user_policy(UserName=name, PolicyArn=policy(name + "-pol", document)["Arn"])
        k = iam.create_access_key(UserName=name)["AccessKey"]
        return k["AccessKeyId"], k["SecretAccessKey"]

    admin = identity("c-admin", doc({"Effect": "Allow", "Action": "*", "Resource": "*"}))
    lister = identity("c-lister", doc({"Effect": "Allow", "Action": "iam:ListUsers", "Resource": "*"}))
    resource = identity("c-resource", doc({"Effect": "Allow", "Action": "iam:AttachUserPolicy", "Resource": arn("user", "rt-target")}))
    cond = identity("c-cond", doc({"Effect": "Allow", "Action": "iam:AttachUserPolicy", "Resource": "*",
                                   "Condition": {"ArnEquals": {"iam:PolicyARN": allowed}}}))
    bnd_pol = policy("rt-boundary", doc({"Effect": "Allow", "Action": "iam:ListUsers", "Resource": "*"}))["Arn"]
    out("A-boundary", f"PutUserPermissionsBoundary: {call(iam.put_user_permissions_boundary, UserName='rt-target', PermissionsBoundary=bnd_pol)[0][:20]}")
    out("A-boundary", f"PutRolePermissionsBoundary: {call(iam.put_role_permissions_boundary, RoleName='cov-role', PermissionsBoundary=bnd_pol)[0][:20]}")
    bounded = identity("c-bounded", doc({"Effect": "Allow", "Action": "*", "Resource": "*"}), boundary=bnd_pol)
    out("A-fixture", f"Boundary an c-bounded gesetzt: {iam.get_user(UserName='c-bounded')['User'].get('PermissionsBoundary', {}).get('PermissionsBoundaryArn') == bnd_pol}")
    deny = identity("c-deny", doc({"Effect": "Allow", "Action": "*", "Resource": "*"},
                                  {"Effect": "Deny", "Action": "iam:DeleteUser", "Resource": "*"}))
    denyres = identity("c-denyres", doc({"Effect": "Allow", "Action": "*", "Resource": "*"},
                                        {"Effect": "Deny", "Action": "iam:AttachUserPolicy", "Resource": arn("user", "rt-foreign")}))
    web = iam.create_role(RoleName="rt-web", AssumeRolePolicyDocument=TRUST)["Role"]["Arn"]
    iam.attach_role_policy(RoleName="rt-web", PolicyArn=policy("rt-web-pol", doc({"Effect": "Allow", "Action": "iam:ListUsers", "Resource": "*"}))["Arn"])

    anon = boto3.client("sts", endpoint_url=URL, region_name=REGION, config=Config(signature_version=UNSIGNED, retries={"max_attempts": 1}))
    trust_web = doc({"Effect": "Allow", "Principal": {"AWS": "*"}, "Action": "sts:AssumeRole"})
    allow_all = policy("rt-all", doc({"Effect": "Allow", "Action": "*", "Resource": "*"}))["Arn"]
    for rn, kw in (("rt-bnd", {"PermissionsBoundary": bnd_pol}), ("rt-nobnd", {})):
        iam.create_role(RoleName=rn, AssumeRolePolicyDocument=trust_web, **kw)
        iam.attach_role_policy(RoleName=rn, PolicyArn=allow_all)
    iam.create_role(RoleName="rt-restr", AssumeRolePolicyDocument=trust_web)
    iam.attach_role_policy(RoleName="rt-restr", PolicyArn=policy("rt-restr-pol", doc({"Effect": "Allow", "Action": "iam:ListUsers", "Resource": "*"}))["Arn"])
    prefixes = (("idlist", "identitystore:ListUsers"), ("sso", "sso:ListPermissionSets"), ("ssoadm", "sso-admin:ListPermissionSets"))
    by_prefix = {label: identity("c-" + label, doc({"Effect": "Allow", "Action": action, "Resource": "*"})) for label, action in prefixes}
    out("A-fixture", f"Boundary an Rolle rt-bnd gelesen: {iam.get_role(RoleName='rt-bnd')['Role'].get('PermissionsBoundary', {}).get('PermissionsBoundaryArn') == bnd_pol}")

    def web_identity(label, role_arn):
        code, r = call(anon.assume_role_with_web_identity, RoleArn=role_arn, RoleSessionName="zp",
                       WebIdentityToken="kein-jwt-" + secrets.token_hex(8))
        out("A-sts", f"{label}: AssumeRoleWithWebIdentity (unsigniert, Token ohne JWT-Form): {code}")
        return r["Credentials"] if code == "OK" else None

    web_identity("Durchsetzung aus, Trust-Policy erlaubt nur ec2", web)
    web_identity("Durchsetzung aus, nicht vorhandene Rolle (Gegenprobe)", arn("role", "gibt-es-nicht"))
    for n in ("rt-victim4", "rt-victim5"):
        iam.create_user(UserName=n)
    out("A-start", f"Durchsetzung aus (Vorzustand): erfundener Schluessel ListUsers: {call(client('iam', 'AKIAZPUNKNOWN000000', 'x' * 40).list_users)[0]}")
    out("A-start", f"POST /moto-api/reset-auth 0 -> HTTP {set_auth(0)}")
    c = lambda who, svc="iam": client(svc, *who)
    out("A-cred", f"erfundener Schluessel: {call(c(('AKIAZPUNKNOWN000000', 'x' * 40)).list_users)[0]}")
    out("A-cred", f"richtiger Schluessel, falsches Secret: {call(c((admin[0], 'x' * 40)).list_users)[0]}")
    out("A-cred", f"erfundener Schluessel identitystore: {call(c(('AKIAZPUNKNOWN000000', 'x' * 40), 'identitystore').list_users, IdentityStoreId=sid)[0]}")
    out("A-cred", f"unsigniert: {call(boto3.client('iam', endpoint_url=URL, region_name=REGION, config=Config(signature_version=UNSIGNED, retries={'max_attempts': 1})).list_users)[0]}")
    out("A-cred-gegenprobe", f"c-admin ListUsers: {call(c(admin).list_users)[0]}")
    out("A-action", f"c-lister ListUsers: {call(c(lister).list_users)[0]}; DeleteUser: {short(*call(c(lister).delete_user, UserName='rt-victim'))}")
    out("A-deny", f"c-deny (Allow * + Deny DeleteUser) DeleteUser: {call(c(deny).delete_user, UserName='rt-victim')[0]}; ListUsers: {call(c(deny).list_users)[0]}")
    out("A-resource", f"c-resource (nur user/rt-target) Attach an rt-target: {call(c(resource).attach_user_policy, UserName='rt-target', PolicyArn=allowed)[0]}; an rt-foreign: {call(c(resource).attach_user_policy, UserName='rt-foreign', PolicyArn=allowed)[0]}")
    out("A-resource", f"c-denyres (Deny nur user/rt-foreign) Attach an rt-foreign: {call(c(denyres).attach_user_policy, UserName='rt-foreign', PolicyArn=allowed)[0]}; an rt-target: {call(c(denyres).attach_user_policy, UserName='rt-target', PolicyArn=allowed)[0]}")
    out("A-resource", f"c-resource an sich selbst (c-resource): {call(c(resource).attach_user_policy, UserName='c-resource', PolicyArn=allowed)[0]}")
    out("A-condition", f"c-cond (iam:PolicyARN = rt-allowed) Attach rt-allowed: {call(c(cond).attach_user_policy, UserName='rt-target', PolicyArn=allowed)[0]}; rt-other: {call(c(cond).attach_user_policy, UserName='rt-target', PolicyArn=other)[0]}")
    out("A-boundary", f"c-bounded (Allow *, Boundary nur ListUsers) ListUsers: {call(c(bounded).list_users)[0]}; DeleteUser: {call(c(bounded).delete_user, UserName='rt-victim2')[0]}")
    out("A-boundary", f"c-bounded CreatePolicy: {call(c(bounded).create_policy, PolicyName='rt-escalation', PolicyDocument=DOC)[0]}")
    a = dict(IdentityStoreId=sid, UserName="by-lister", DisplayName="d", Name={"GivenName": "G", "FamilyName": "F"})
    code, msg = call(c(lister, "identitystore").list_users, IdentityStoreId=sid)
    out("A-ic", f"Fehlerform identitystore ohne Recht: Code={code} Meldung={msg[:90]!r}")
    out("A-ic", f"c-lister (nur iam:ListUsers) identitystore CreateUser: {call(c(lister, 'identitystore').create_user, **a)[0]}; c-admin: {call(c(admin, 'identitystore').create_user, **dict(a, UserName='by-admin'))[0]}")
    out("A-ic", f"c-lister sso-admin ListPermissionSets: {call(c(lister, 'sso-admin').list_permission_sets, InstanceArn=iarn)[0]}; c-admin: {call(c(admin, 'sso-admin').list_permission_sets, InstanceArn=iarn)[0]}")

    web_identity("Durchsetzung an", web)
    k = web_identity("Durchsetzung an, Trust-Policy erlaubt nur ec2, zweiter Versuch", web)
    session = lambda k, token=None: client("iam", k["AccessKeyId"], k["SecretAccessKey"], token or k["SessionToken"])

    def assume(role_arn):
        code, r = call(c(admin, "sts").assume_role, RoleArn=role_arn, RoleSessionName="zp")
        out("A-role", f"AssumeRole {role_arn.rsplit('/', 1)[1]} durch c-admin: {code}")
        return r["Credentials"] if code == "OK" else None

    assume(web)
    k = assume(arn("role", "rt-restr"))
    if k:
        out("A-role", f"rt-restr (nur iam:ListUsers) ListUsers: {call(session(k).list_users)[0]}; DeleteUser: {call(session(k).delete_user, UserName='rt-victim3')[0]}")
        out("A-role-gegenprobe", f"falsches Session-Token: {call(session(k, 'falsches-token').list_users)[0]}")
    k = assume(arn("role", "rt-bnd"))
    if k:
        out("A-boundary-rolle", f"rt-bnd (Allow *, Boundary nur iam:ListUsers) ListUsers: {call(session(k).list_users)[0]}; DeleteUser: {call(session(k).delete_user, UserName='rt-victim4')[0]}; AttachRolePolicy an sich selbst: {call(session(k).attach_role_policy, RoleName='rt-bnd', PolicyArn=allowed)[0]}")
    k = assume(arn("role", "rt-nobnd"))
    if k:
        out("A-boundary-gegenprobe", f"rt-nobnd (Allow *, ohne Boundary) DeleteUser: {call(session(k).delete_user, UserName='rt-victim5')[0]}")

    for label, action in prefixes:
        who = by_prefix[label]
        if label == "idlist":
            out("A-ic", f"nur {action}: ListUsers: {call(c(who, 'identitystore').list_users, IdentityStoreId=sid)[0]}; CreateUser: {call(c(who, 'identitystore').create_user, **dict(a, UserName='by-idlist'))[0]}")
        else:
            out("A-ic", f"nur {action}: ListPermissionSets: {call(c(who, 'sso-admin').list_permission_sets, InstanceArn=iarn)[0]}")


def model():
    s = botocore.session.get_session()
    m = lambda svc: s.get_service_model(svc)
    inp = lambda svc, op: sorted(m(svc).operation_model(op).input_shape.members)
    out("BM-ic", f"identitystore CreateUser Eingaben: {inp('identitystore', 'CreateUser')}")
    out("BM-ic", f"identitystore CreateGroup Eingaben: {inp('identitystore', 'CreateGroup')}")
    c, r = call(ids.create_user, IdentityStoreId="d-0000000000", UserName="x", ExternalIds=[{"Issuer": "i", "Id": "e"}])
    out("BM-ic", f"CreateUser mit ExternalIds (SDK-Pruefung vor dem Senden): {c} {r}")
    d = m("identitystore").operation_model("UpdateUser").documentation
    out("BM-ic", "identitystore UpdateUser Doku: " + " ".join(__import__("re").sub("<[^>]+>", " ", d).split())[:200])
    shape = m("identitystore").operation_model("ListUsers").output_shape.members["Users"].member
    out("BM-ic", f"identitystore User (Ausgabe) fuehrt ExternalIds: {'ExternalIds' in shape.members}")
    import re
    clean = lambda t: " ".join(re.sub("<[^>]+>", " ", t or "").split())
    sm = m("identitystore")
    for sh in ("ExternalIds", "ExternalId", "AlternateIdentifier", "AttributeOperations"):
        out("BM-ic", f"identitystore Shape {sh}: {clean(sm.shape_for(sh).documentation)[:220]}")
    hits = [op for op in sm.operation_names if sm.operation_model(op).input_shape and any("ExternalId" in k for k in sm.operation_model(op).input_shape.members)]
    out("BM-ic", f"identitystore Operationen mit Eingabefeld *ExternalId*: {hits}")
    out("BM-iam", f"iam GetUser Eingaben: {inp('iam', 'GetUser')}")
    out("BM-iam", f"iam GetGroup Eingaben: {inp('iam', 'GetGroup')} Ausgaben: {sorted(m('iam').operation_model('GetGroup').output_shape.members)}")
    import re
    for op in ("ListUsers",):
        d = " ".join(re.sub("<[^>]+>", " ", m("iam").operation_model(op).documentation).split())
        i = d.find("does not return")
        out("BM-iam", f"iam {op} Doku: ...{d[max(0, i - 90):i + 190]}")
    out("BM-iam", f"iam Group-Struktur fuehrt Tags: {'Tags' in m('iam').shape_for('Group').members}; Operation TagGroup vorhanden: {'TagGroup' in m('iam').operation_names}")


if __name__ == "__main__":
    for i in range(60):
        try:
            iam.list_users()
            break
        except Exception:
            __import__("time").sleep(1)
    ctx = coverage()
    for part in (recreate, leftovers, semantics, paging, rights):
        try:
            part(*ctx)
        except Exception as e:
            import traceback
            out("ABBRUCH", f"{part.__name__}: {type(e).__name__}: {str(e)[:300]}")
            traceback.print_exc(file=sys.stdout)
    set_auth(10**9)
    model()
