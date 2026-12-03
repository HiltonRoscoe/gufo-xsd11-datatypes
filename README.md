# gUFO-XSD 1.1 Part 2 Datatypes

A gUFO specification ontology of W3C XML Schema Definition Language (XSD) 1.1 Part 2: Datatypes, W3C Recommendation 5 April 2012. Namespace `https://hiltonroscoe.com/ns/gufo/xsddt#`. Turtle prefix `xsddt`.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. The spine declares `cov:clauseNumber` and does not import the vocabulary.

## Edition

W3C XML Schema Definition Language (XSD) 1.1 Part 2: Datatypes, W3C Recommendation 5 April 2012. The pinned copy is `references/REC-xmlschema11-2-20120405.html`. No corrigendum is in force. XML Schema Part 2: Datatypes Second Edition, 28 October 2004, is an earlier edition. It is cited and not imported.

## Value decision

A datatype that classifies values is a `gufo:Type` and is not an abstract individual. An atomic value is the abstract individual. The datatype class is not a subclass of the value it classifies. The decision is in `ontology/values.ttl`, before any datatype class and before any XDM class. No XDM class is declared. IEEE 754-2008 and ISO 8601 value-space constructions stay recorded.

## Reference decisions

Section 1.3 leaves the XML 1.0 and XML 1.1 datatype definitions implementation-defined, and the bibliographic entries allow a later edition. The modeled edition of one of those documents is not the edition of every alternative this Recommendation allows. The spine imports gUFO and markup only. XML 1.0 Fifth Edition, XML 1.1 Second Edition, Namespaces in XML 1.0 Third Edition, and Namespaces in XML 1.1 Second Edition are citations plus `markup:alignsWith`. `xml11:Element`, `xml11:Document`, and `xmlns11:ExpandedName` are not redeclared as classes.

## Gate

```powershell
.\ci\gate.ps1
```

On a Unix checkout, `./mvnw test`. Sibling checkouts `../gufo-markup` and `../gufo-citation` supply the markup import and the citation vocabulary. `GUFO_SIBLINGS` may point at a directory that holds those checkouts when they are not siblings of this repository.

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the gUFO use-rules audit, the competency catalog, clause coverage, and the reference audit. `cq/foundational-cq.ttl` and `cq/values-cq.ttl` are the question lists. A negative is an inconsistency probe or an asserted `owl:disjointWith`.

Definitions in the Turtle are original wording. `xsddt:specQuote` is declared and unused.

## Event-B

Clause 5 is a transition. A conforming processor assesses a literal and ends accepted when that literal is in the datatype's lexical space, and rejected when it is not. The development is `eventb/datatype-assessment/`. The clause-by-clause registry is `eventb/datatype-assessment-coverage.ttl`. It does not import a reasoned module, and no reasoned module imports the Event-B coverage vocabulary.

The whiteSpace replace and collapse substitutions stay recorded. The checker rejects the character rewrite, so the development does not replace that rewrite with a phase. XML 1.0, XML 1.1, and both Namespaces editions are already upstream and are not restated.

## Layout

```
references/REC-xmlschema11-2-20120405.html
ontology/foundational.ttl       spine. Imports gUFO and markup. No domain class
ontology/values.ttl             value decision, then datatypes and values
ontology/builtins.ttl           primitive, ordinary, and list datatypes
ontology/facets.ttl             fundamental and constraining facets
ontology/conformance.ttl        processor, assessment, invalidity
ontology/alignment.ttl          markup:alignsWith only
ontology/references.ttl         citation records
ontology/values-abox.ttl        examples
ontology/clauses.ttl            leaf manifest
ontology/coverage.ttl           one Coverage- entry per leaf
cq/                             competency-question catalogs
eventb/datatype-assessment/     Camille context, abstract machine, concrete machine
eventb/datatype-assessment-coverage.ttl
docs/clause-map.md
```
