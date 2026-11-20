# Impact Faible

* Remove the 'ApiResponses' wrapper from this annotation group [java:S1710]
* Move this file to a named package [java:S1220]
* Rename this generic name to match the regular expression '^[A-Z][0-9]?$' [java:S119]
* Rename this bean to match the regular expression '^[a-z][a-zA-Z0-9]*$' [java:S6830]


# Impact Moyen

* Remove this field injection and use constructor injection instead [java:S6813]
* Explicitly specify the time zone by passing a ZoneId or a Clock to the .now() method [java:?]
* Replace this use of System.out by a logger [java:S106]
* Add a private constructor to hide the implicit public one [java:S1118]


# Impact Important

* Replace this persistent entity with a simple POJO or DTO object [java:S4684]
* Add at least one assertion to this test case [java:S2699]
