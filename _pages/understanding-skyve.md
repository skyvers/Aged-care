---
title: "How the Skyve pieces fit together"
permalink: /understanding-skyve/
excerpt: "Follow one field from metadata to generated Java and the browser"
toc: true
sidebar:
  title: "Index"
  nav: docs
---

Added 2 December 2026: this worked example connects the tutorial's metadata, generated code and screens.

Foundry helps you describe an application; Skyve uses that description to provide its behaviour. The XML files are **metadata**: definitions of documents, fields, relationships, views, queries and permissions. Java adds business rules where the metadata alone is not enough.

You can read this page before starting the tutorial, then revisit the file examples after [setting up your local project]({{ '/chapter3/' | relative_url }}).

## Follow Room No. from definition to screen

Use the existing Room No. field rather than adding another field. These paths are relative to the project root.

| Step | Where to look | What it means |
| --- | --- | --- |
| Define the value | `Resident.xml` | The `roomNo` attribute is an integer belonging to a Resident. |
| Generate Java | `Resident.java` | Generate Domain produces the matching property, getter and setter. |
| Choose a form widget | `_residentInfo.xml` | A widget with `binding="roomNo"` edits that same property. |
| Choose list columns | `agedCare.xml` | The `qResident` query chooses what the Resident list displays. |
| Add a rule when needed | `ResidentBizlet.java` | A Bizlet adds document lifecycle behaviour; it is not needed just to display this field. |

Find these files at the following project-relative paths (the long paths can be scrolled or copied):

```text
src/main/java/modules/agedCare/Resident/Resident.xml
src/generated/java/modules/agedCare/domain/Resident.java
src/main/java/modules/agedCare/Resident/views/_residentInfo.xml
src/main/java/modules/agedCare/agedCare.xml
src/main/java/modules/agedCare/Resident/ResidentBizlet.java
```

The document definition contains:

```xml
<integer name="roomNo">
    <displayName>Room No.</displayName>
</integer>
```

After Generate Domain, find `getRoomNo()`, `setRoomNo(Integer roomNo)` and `roomNoPropertyName` in the generated `Resident` class. The view uses the **attribute name** `roomNo`, not its display label `Room No.`. Names and capitalisation must match.

An edit-view row can bind to it like this:

```xml
<row>
    <item>
        <textField binding="roomNo" />
    </item>
</row>
```

Skyve combines the document and view metadata to render the field and process its value. A custom edit view controls layout; it does not create another database field. A list query controls its columns; hiding a column does not remove the stored value.

## What should I edit?

Edit document/view/module XML and your own Bizlets or Actions. Generate Domain validates the metadata and regenerates the Java domain classes. Do not put custom business logic in generated classes: generation can replace your edits. Use the extension points demonstrated in the [Bizlets chapter]({{ '/ch4-bizlets/' | relative_url }}).

| Change | Next check |
| --- | --- |
| Attribute name, type or relationship | Run Generate Domain, resolve metadata/compiler errors, then rebuild and redeploy. |
| View layout or a list column | Check the binding against the document; rebuild/redeploy your local app and reopen the screen. |
| Bizlet or Action Java | Compile and run the relevant tests, then rebuild/redeploy and exercise the behaviour. |
| Roles or action privileges | Redeploy, sign out and sign in as each separate test user. |

For the local build, use the commands in [Local Docker Deployment]({{ '/local-docker-deployment/' | relative_url }}); the [Eclipse walkthrough]({{ '/chapter3/' | relative_url }}) shows the IDE route. A successful build checks the files, while a browser check confirms that the deployed application is the one you meant to test.

## From this example to your own application

The same pieces apply to another business process: documents describe its records, relationships connect them, views and queries present them, roles define access, and Bizlets/Actions add rules. You do not need a custom Java class for every field or screen.

Continue with [No-code Development]({{ '/chapter2/' | relative_url }}) or use the [verification exercises]({{ '/verify-your-application/' | relative_url }}) after completing the chapters.
