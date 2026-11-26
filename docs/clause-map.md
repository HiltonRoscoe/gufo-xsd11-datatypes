# Clause-to-phase map

W3C XML Schema Definition Language (XSD) 1.1 Part 2: Datatypes, W3C Recommendation 5 April 2012. No corrigendum is in force. The pinned copy is `references/REC-xmlschema11-2-20120405.html`.

XML Schema Part 2: Datatypes Second Edition, 28 October 2004, is an earlier edition. Citation only. It is not imported.

## Value decision

A datatype that classifies values is a `gufo:Type`. An atomic value is an abstract individual. `AtomicDatatype` categorizes `AtomicValue`, `ListDatatype` categorizes `ListValue`, and `UnionDatatype` categorizes `SimpleValue`. No XDM class is declared. The owner `https://hiltonroscoe.com/ns/gufo/xdm#` has no repository. The decision is the comment at the top of `ontology/values.ttl`, before any class.

## How this ontology refers to others

| Construct | Relation | Where it is written |
|---|---|---|
| gUFO | Import | The spine and every reasoned module |
| markup | Import | The spine. Publication, formal language, constraint, violation, and alignsWith |
| citation vocabulary | Import of the citation module only | `ontology/references.ttl`. The spine does not import it |
| XML 1.1 Second Edition, 16 August 2006 | Citation and alignsWith | Section 1.3 also allows XML 1.0 and a later edition. Not an import. `SimpleTypeElement` aligns with `xml11:Element` as a named individual |
| XML 1.0 Fifth Edition, 26 November 2008 | Citation and alignsWith | Same section. Not an import. `SimpleTypeElement` aligns with the XML 1.0 element as a named individual |
| Namespaces in XML 1.1 Second Edition, 16 August 2006 | Citation and alignsWith | Section 1.3 also allows the 1.0 definitions. `QName` aligns with `xmlns11:ExpandedName` as a named individual |
| Namespaces in XML 1.0 Third Edition, 8 December 2009 | Citation and alignsWith | Same section. `QName` aligns with the 1.0 expanded name as a named individual |
| XSD 1.0 Part 2 Second Edition, 28 October 2004 | Citation | Earlier edition. No modeledBy. Year zero is the local witness |
| IEEE 754-2008 | Citation, value space recorded | Appendix D.1. No local text |
| ISO 8601 | Citation, value space recorded | Appendix D.2. No local text |
| XDM Second Edition, 14 December 2010 | Citation | Assertions evaluation. No repository, no import, no class |
| XPath 2.0 and Functions and Operators, 14 December 2010 | Citation | No repository for the functions owner. No import |
| XSD 1.1 Part 1 Structures, 5 April 2012 | Citation | No ontology |

`xml11:Element`, `xml11:Document`, and `xmlns11:ExpandedName` are not redeclared as classes.

## Phases

| Phase | Module | Leaves |
|---|---|---|
| P1 | `ontology/values.ttl`, `ontology/builtins.ttl`, `ontology/facets.ttl`, `ontology/conformance.ttl` | 1.1, 1.3, 2.1, 2.2, 2.3, 2.4.1, 3.2, 3.3, 3.4, 4.1, 4.2, 4.3, 4.3.13, 5, 5.4, D.1, D.2, E, G |

The leaf enumeration is `ontology/clauses.ttl`. Coverage is `ontology/coverage.ttl`.

## Leaf status

- 1.1 encoded by the recommendation. The earlier edition is cited. Year zero is disjoint from the earlier edition's date.
- 1.3 encoded by the implementation-defined choice of XML edition definitions.
- 2.1 encoded by `Datatype`, a `gufo:Type`.
- 2.2 encoded by `AtomicValue`, an abstract individual.
- 2.3 encoded by `Literal` and the lexical mapping `denotes`.
- 2.4.1 encoded by the atomic, list, and union powertypes.
- 3.2 encoded by `anyAtomicType`. `anyType` stays a higher-order type because complex values are not individuals of this part.
- 3.3 encoded by the primitive datatypes, including `string`.
- 3.4 encoded by the ordinary built-ins, including `integer` and the three list datatypes.
- 4.1 encoded by `SimpleTypeDefinition`. The element is a functional complex and is not the definition.
- 4.2 encoded by `FundamentalFacet`.
- 4.3 encoded by `ConstrainingFacet`.
- 4.3.13 recorded. Assertion evaluation needs XPath 2.0 and an XDM representation. The facet class remains.
- 5 encoded by `DatatypeProcessor` and `Assessment`.
- 5.4 not-applicable. The minimum sizes of infinite datatypes are a numeric limit.
- D.1 recorded. IEEE 754-2008 has no local text. `float` and `double` remain.
- D.2 recorded. ISO 8601 has no local text. The date and time classes remain.
- E recorded. The arithmetic functions are not OWL axioms.
- G recorded. A Unicode character-class match is not an OWL 2 DL axiom.

Later productions, including each primitive's lexical production, are not leaves of this claim.
