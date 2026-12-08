# ABAC Policy Enforcement Framework (`myabac`)

## Requirements
- Java Development Kit (JDK) 17 or newer (`javac` and `java` available on `PATH`).

## Compilation
From the directory containing the `.java` source files, compile all source files:

```bash
javac *.java
```

(Alternatively, `javac myabac.java` will also compile all dependent classes in the same directory.)

## Running the Program
Run `myabac` with two arguments: the `.abac` policy file and the access requests file:

```bash
java myabac <policy-file.abac> <requests-file.txt>
```

### Examples
```bash
java myabac university.abac university-requests.txt
java myabac healthcare.abac healthcare-requests.txt
```

Each access request prints `Permit` or `Deny` on its own line in the order the requests appear in the input file.

## Source Files
- `AttributeValue.java` — Represents atomic (single-valued) and set (multi-valued) attributes.
- `Entity.java` — Represents an attributed subject or resource.
- `Condition.java` — Represents and evaluates subject/resource condition conjuncts (`[`, `]`).
- `Constraint.java` — Represents and evaluates subject-resource attribute constraints (`>`, `[`, `]`, `=`).
- `Rule.java` — Represents and evaluates an ABAC rule `rule(subCond; resCond; acts; cons)`.
- `AbacPolicy.java` — Stores policy subjects, resources, and rules, and evaluates access requests.
- `AbacParser.java` — Parses `.abac` policy files into an `AbacPolicy`.
- `myabac.java` — CLI driver program.
