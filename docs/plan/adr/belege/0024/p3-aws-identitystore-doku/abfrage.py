"""Abfrage der AWS-Dokumentation zu ExternalIds im Identity Store. Gibt Adresse, Abrufdatum und Seitentext aus."""
import datetime
import html.parser
import re
import urllib.request

BASE = "https://docs.aws.amazon.com/singlesignon/latest/IdentityStoreAPIReference/"
PAGES = ["API_CreateUser", "API_CreateGroup", "API_UpdateUser", "API_UpdateGroup", "API_AttributeOperation",
         "API_ExternalId", "API_GetUserId", "API_AlternateIdentifier", "API_User"]


class Text(html.parser.HTMLParser):
    def __init__(self):
        super().__init__()
        self.parts, self.depth, self.skip = [], 0, 0

    def handle_starttag(self, tag, attrs):
        if tag in ("script", "style"):
            self.skip += 1
        if dict(attrs).get("id") == "main-col-body":
            self.depth = 1
        elif self.depth and tag == "div":
            self.depth += 1
        if tag in ("p", "h1", "h2", "h3", "dt", "dd", "li", "pre"):
            self.parts.append("\n")

    def handle_endtag(self, tag):
        if tag in ("script", "style"):
            self.skip -= 1
        if self.depth and tag == "div":
            self.depth -= 1

    def handle_data(self, data):
        if self.depth and not self.skip:
            self.parts.append(data)


for page in PAGES:
    url = BASE + page + ".html"
    print(f"===== {url}\nAbruf: {datetime.date.today().isoformat()}")
    try:
        with urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": "doc-probe"}), timeout=30) as r:
            parser = Text()
            parser.feed(r.read().decode("utf-8", "replace"))
    except OSError as error:
        print(f"Fehler: {error}")
        continue
    lines = [re.sub(r"\s+", " ", x).strip() for x in "".join(parser.parts).split("\n")]
    print("\n".join(x for x in lines if x))
