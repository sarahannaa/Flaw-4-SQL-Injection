# Flaw 4: Dynamic SQL Injection

## Overview
Demonstrates how building SQL queries by string concatenation allows
SQL Injection, and how PreparedStatement prevents it. Local mock
environment using Java and an in-memory H2 database, with dummy data.
No real systems or customer data involved.

## Files
- FinCoreSqliDemo.java: vulnerable and secure login demo
- attack-flow-diagram.png: attack flow diagram
- screenshots/: output of vulnerable and secure login tests

## How to run
1. Install a JDK (version 11 or newer)
2. Download h2-2.2.224.jar from Maven Central and place it in the same folder
3. Compile: javac -cp h2-2.2.224.jar FinCoreSqliDemo.java
4. Run (Windows): java -cp ".;h2-2.2.224.jar" FinCoreSqliDemo

## Demo video
[Link here]

## Summary
- Vulnerability: SQL Injection (CWE-89)
- Root cause: dynamic SQL built using direct string concatenation
- Impact: authentication bypass, unauthorised data access
- Mitigation: parameterised queries using PreparedStatement
