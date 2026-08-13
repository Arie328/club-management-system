import codecs

with codecs.open('backend/pom.xml', 'r', 'utf-8-sig') as f:
    content = f.read()

pg_dep = """        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
"""

marker = '<artifactId>mysql-connector-j</artifactId>'
start = content.find(marker)
end = content.find('</dependency>', start) + len('</dependency>')

new_content = content[:end] + '\n' + pg_dep + content[end:]

with codecs.open('backend/pom.xml', 'w', 'utf-8') as f:
    f.write(new_content)

print(f"Done! File size: {len(new_content)}")
print("Contains postgresql:", 'postgresql' in new_content)
