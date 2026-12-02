---
title: "Verify your application"
permalink: /verify-your-application/
excerpt: "Check the model, roles and review workflow with fictional records and a small automated test"
toc: true
sidebar:
  title: "Index"
  nav: docs
---

Added 2 December 2026: these checkpoints show what to verify after completing the tutorial examples.

Use an isolated local application and fictional records. Complete the relevant chapter before running its checkpoint. The expected results below describe the completed tutorial, including its corrected review action and view examples.

## Checkpoints as you learn

| After | Exercise | Expected result |
| --- | --- | --- |
| Documents and relationships | Create two fictional Facilities and a Resident linked to one of them. | The Resident shows the selected Facility; opening the other Facility does not list that Resident. |
| List/edit views | Set Room No. to `12`, save, leave the screen and reopen the Resident. | The value is still `12`; it is the same record property wherever the binding is used. |
| Resident ID Bizlet | Create a Resident, save it, then edit and save it again. | The first save assigns the ID; later saves preserve it. |
| Assessment Bizlet | Start a new Assessment from a Resident. | Creation time and creator are populated; review time and reviewer are blank. |
| Roles and conditions | Sign out and sign in separately as Carer, Nurse and Manager. | Menus, document operations and the Reviewed action match the [role comparison]({{ '/ch3-roles/#check-the-different-access-controls' | relative_url }}). |
| Reviewed action | Follow the two-user exercise below. | Saving the review keeps the original creator and creation time. |

A filtered Facility list demonstrates a view's filter. It is not proof that a user is authorised to access only that Facility's residents. Likewise, a hidden widget is not proof of field protection through other entry points.

## Try the complete Carer-to-Nurse workflow

1. Sign in as a Carer assigned only the tutorial's Carer group and required basic access. Open a fictional Resident and add an Assessment. Check creator/time and enter fictional notes.
2. Save the Assessment and its parent Resident as required by the screen, then leave and reopen the record. Record the creator and creation time so you can compare them later. Check that neither the Assessment detail nor the Resident summary reveals the Pain/Behaviour fields, and that Reviewed is unavailable.
3. Sign out. Sign in as a Nurse assigned the tutorial's Nurse group and open that same Assessment.
4. Click **Reviewed**. Check that the nurse and review time appear, while creator and creation time stay the same. The example Action changes the bean; it contains no persistence save call.
5. Complete the Save operation, including the parent Resident when editing its child Assessment. Leave the screen and reopen the record to verify that all four attribution values persisted.
6. Sign in as a Manager to check Facility access. CRUD permission alone does not grant the Reviewed action; the tutorial grants that action to Nurses.

Use separate users rather than one user with all three groups. Roles are additive, so extra roles can make an incorrect restriction appear to work.

## Add a small automated test

The repository already includes JUnit and `util.AbstractH2Test`. After implementing `AssessmentBizlet.newInstance()`, save this class as `src/test/java/modules/agedCare/TutorialAssessmentTest.java`:

```java
package modules.agedCare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.skyve.CORE;

import modules.agedCare.domain.Assessment;
import util.AbstractH2Test;

class TutorialAssessmentTest extends AbstractH2Test {
    @Test
    void newAssessmentRecordsItsCreatorWithoutBeingReviewed() {
        Assessment assessment = Assessment.newInstance();

        assertNotNull(assessment.getCreatedBy());
        assertEquals(CORE.getUser().getId(), assessment.getCreatedBy().getBizId());
        assertNotNull(assessment.getAssessmentCreatedTime());
        assertNull(assessment.getAssessmentReview());
        assertNull(assessment.getNurse());
    }
}
```

From the project root, run:

```sh
mvn -Dtest=TutorialAssessmentTest test
```

Expected result: **1 test run, 0 failures, 0 errors, 0 skipped**. The supplied base class uses an in-memory H2 database and test content under `target/test/content`; it does not log into your deployed application. The test checks the Bizlet's initial values, not browser visibility or the complete review/save workflow.

Run the existing suite with `mvn test` after further code changes. Read the failed assertion and the report under `target/surefire-reports` before changing the implementation. A skipped test has not passed; check why it was skipped. Some generated domain-value tests use assumptions when their document has no Bizlet, so a skip can mean that the check does not apply.

## If a checkpoint fails

| Symptom | Where to look first |
| --- | --- |
| Generate Domain rejects XML | Its first metadata error, the XML closing tags and the schema named in the file. |
| Java cannot find a getter or setter | The attribute's exact name and whether Generate Domain has run since it changed. |
| The browser still shows the old layout | The deployed artifact/server, successful redeployment and the record reopened in the browser. |
| A user sees an unexpected menu or action | Every group assigned to that user, module roles, action privileges and a fresh sign-in. |
| A value changes on screen but disappears after reopening | Whether the Action only changed the bean, and whether the required child/parent Save completed. |

Keep the error text, chapter, changed file and expected/actual result when asking for help. Do not include passwords or real resident data.
