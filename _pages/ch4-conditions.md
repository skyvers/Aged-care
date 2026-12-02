---
title: "Conditions"
permalink: /ch4-conditions/
excerpt: "Adding Conditions to your Skyve application"
toc: false
sidebar:
  title: "Index"
  nav: docs
---

In the Assessment document, users with the `Carers` role should not see Pain or Behaviour assessments on the tutorial screens.

Updated 2 December 2026: these conditions control screen visibility and do not establish field access restrictions for APIs or exports.

This can be achieved in Skyve by declaring a condition. In particular, we can have a condition to determine the visibility of some specified attributes on the screen. To begin with, we define the condition in the `Assessment.xml` file. We will define this condition as follows:

```xml
<conditions>
	<condition name="roleCarer">
		<expression><![CDATA[isUserInRole("agedCare", "Carers")]]></expression>
	</condition>
</conditions>
```

Once the condition is defined, we can control the visibility of the assessments in the view as below:

Open `_assessmentDetail.xml` and set `invisible="roleCarer"` on the Pain and Behaviour assessment widgets.

Keep Pain and Behaviour columns out of the Resident Assessments grid, as shown in the [edit-view examples]({{ site.url }}{{ site.baseurl }}ch3-edit-views/).

![Carer visibility](../doc_src_img/chapter8/9.jpg "Carer visibility")

To test the changes, generate domain and re-deploy the server.

Login as a Carer

![Carer Signin](../doc_src_img/chapter8/7.jpg "Carer Signin")

Open an Assessment and the Resident Assessments tab, and check that neither screen displays Pain or Behaviour assessments when signed in as a Carer.

![Carer assessments](../doc_src_img/chapter8/10.jpg "Carer assessments")

Continue to [Bizlets]({{ site.url }}{{ site.baseurl }}ch4-bizlets/)