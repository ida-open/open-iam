"""Je zitierter Stelle Seite und kurzer Auszug aus dem Text des Handbuchs.

Aufruf: auszug.py <textdatei>. Die Textdatei trennt Seiten mit Seitenvorschubzeichen; Seite = Index + 1.
Je Stelle: Seite, Suchmuster der ersten Zeile, Zahl der Zeilen (Leerzeilen zählen nicht).
"""
import hashlib
import re
import sys

STELLEN = [
    (13, r"OAuth 2\.0: If your client", 3), (13, r"Accessing APIs using HTTP Basic", 1),
    (15, r"Prerequisites", 4), (16, r"grant_type: password", 3), (17, r"urn:ietf:params:oauth:grant-type:jwt-", 2),
    (19, r"2\. Obtain a SAML assertion", 4), (25, r"You have the following options", 4),
    (29, r"company_id: Required", 6), (40, r"All API responses now include", 2), (41, r"Retry-After", 3),
    (90, r"A metadata request using \$metadata", 3), (90, r"Entity1>,<Entity2>", 1), (91, r"Entity\('User'\)\?", 1),
    (91, r'"insertable": false', 1), (92, r"Use the refreshMetadata function", 2),
    (93, r"sap:upsertable\s+True\s+Instances", 1), (93, r"sap:required\s+false", 1),
    (93, r"sap:updatable\s+true\s+Values", 2),
    (138, r"Both types of pagination return", 2), (138, r"Do not change the URL", 1),
    (139, r"cursor-based pagination is only supported", 3),
    (140, r"Snapshot-based pagination is supported in most", 4), (140, r"X-SF-Paging: offset", 1),
    (140, r"Do not use &paging=snapshot together", 1),
    (141, r"Maximum number of records expanded", 1), (141, r"Maximum number of consecutive", 3),
    (144, r"The default and maximum page size", 1), (144, r"custom page size must be smaller", 1),
    (147, r"The merge operation|OData offers the merge operation", 3),
    (149, r"The upsert operation is a custom function", 3), (149, r"failure in upserting one record", 1),
    (150, r"Existing record has been|Successful\. An existing", 2),
    (160, r"incremental \(default\)", 3), (160, r"If there are multiple time slices", 3),
    (262, r"429 Too Many Requests", 2), (262, r"Maximum number of records in upsert", 1),
    (453, r"The User entity represents an employment", 2), (453, r"A person might have more than one user", 2),
    (453, r"non-effective-dated object", 2), (455, r"Employee Export permission is required", 2),
    (457, r"Inactive users are not returned", 3), (457, r"If the user doesn't exist, the upsert", 2),
    (458, r"The User entity doesn't support concurrent", 1), (458, r"HRIS sync job can overwrite|active HRIS", 2),
    (458, r"The userId, username, and status", 1), (460, r"^\s*username\s+Username", 3),
    (492, r"dynamic groups are refreshed", 2),
    (495, r"allows you to query whether a user ID", 2), (495, r"isPrimaryAssignment&\$format", 1),
    (502, r"Update a User with PUT|You can use a PUT request", 3), (502, r"Unlike PUT, a merge operation", 2),
    (623, r"Upsert operation is supported", 2), (623, r"PerEmail$", 1),
    (624, r"This permission allows users to", 3), (625, r"This permission allows users to", 3),
    (645, r"Effective-dated entities, including", 3), (646, r"If no asOfDate parameter", 3),
    (646, r"If you only specify fromDate", 3), (650, r"can only apply to the first effective-dated", 2),
    (651, r"each update is assigned a sequence", 2),
    (665, r"Snapshot-based pagination is supported by all", 2),
    (736, r"Business Keys: personIdExternal \+ userId", 2), (737, r"assignmentClass\s+The assignment class", 6),
    (738, r"lastDateWorked", 1), (743, r"Business Keys: personIdExternal \+ userId \+ endDate", 2),
    (744, r"endDate\s+Termination date", 1), (745, r"lastDateWorked\s+This property", 3),
    (758, r"managerId\s+This property shows the user ID", 3),
    (1258, r"HRIS Element ID:emailInfo", 3), (1259, r"Business Email Address|for business email", 3),
    (1259, r"To delete a record, use the upsert", 2), (1260, r"filter=emailType eq", 3),
    (1260, r"update a user's business Email", 1), (1262, r"If there are no employments with an end", 2),
    (1681, r"operation always returns|Please note that the operation", 2),
    (1681, r"Internal user data refers", 2), (1682, r"isECRecord=true means", 2),
    (1702, r'"isPrimary": true', 1),
    (28, r"IP Restriction Management", 3), (28, r"https://<API-Server>/oauth/token", 1),
    (140, r"If an entity is MDF-based", 2), (262, r"Maximum number of expressions in the", 2),
    (457, r"query all users, use query option|filter=status", 3), (498, r'"endDate": null', 1), (499, r'"startDate":', 1),
    (736, r"The entity contains information such as the termination", 2),
    (19, r"Bind to Users\s", 3), (20, r"A business user in this context", 3), (20, r"A technical user is a system", 2),
    (20, r"The binding of business users and technical users", 15),
    (738, r"hiringNotCompleted\s", 12), (738, r"Instead of granting access full access", 7),
    (741, r"candidates created in Onboarding:", 8),
    (460, r"The following statuses are available", 6), (505, r"By default, you can't", 3),
    (506, r"Parameter processInactiveEmployees", 2),
]


def main(path):
    roh = open(path, "rb").read()
    seiten = roh.decode("utf-8", errors="replace").split("\f")
    print("Quelle: SAP SuccessFactors API Reference Guide, 2H 2026 (2026-11-13)")
    print("Adresse: https://help.sap.com/doc/a7c08a422cc14e1eaaffee83610a981d/2611/en-US/SF_HCM_OData_API_DEV.pdf")
    print("Abgerufen: 2026-12-01")
    print("SHA-256 der Textfassung:", hashlib.sha256(roh).hexdigest())
    fehlt = 0
    for nummer, muster, zahl in STELLEN:
        zeilen = [" ".join(z.split()) for z in seiten[nummer - 1].split("\n")]
        zeilen = [z for z in zeilen if z]
        regel = re.compile(muster.replace(r"\s+", " ").replace(r"^\s*", "^"))
        treffer = next((i for i, z in enumerate(zeilen) if regel.search(z)), None)
        if treffer is None:
            print(f"\nS. {nummer}: NICHT GEFUNDEN: {muster}")
            fehlt += 1
            continue
        print(f"\nS. {nummer}:")
        for z in zeilen[treffer : treffer + zahl]:
            print("  " + z)
    print(f"\nStellen: {len(STELLEN)}, nicht gefunden: {fehlt}")


if __name__ == "__main__":
    main(sys.argv[1])
