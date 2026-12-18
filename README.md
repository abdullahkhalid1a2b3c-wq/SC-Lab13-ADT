# SC-Lab13-ADT: Abstract Data Type - Graph Implementation

**Course:** SE-314 Software Construction  
**Lab:** Lab 13 — Abstract Data Type (MIT 6.005 Spring 2016 Problem Set 2, Problems 1–2)  
**Student:** Muhammad Abdullah Khalid  
**CMS ID:** 509741  
**Class/Section:** BESE-15B  
**Institution:** School of Electrical Engineering and Computer Science (SEECS), NUST, H-12 Islamabad  
**Date:** 18th December 2026  
**Instructor:** Dr. Sidra Sultana  
**Lab Engineer:** Mr. Aftab Farooq  
**GitHub Repository:** https://github.com/abdullahkhalid1a2b3c-wq/SC-Lab13-ADT

---

## Project Overview

This project implements a mutable, weighted, directed graph ADT (`Graph<L>`) with two concrete representations:

1. **ConcreteEdgesGraph** — Edge-centric representation using a `Set<String>` for vertices and `List<Edge>` for edges
2. **ConcreteVerticesGraph** — Vertex-centric representation using a `List<Vertex>` where each Vertex maintains its own incoming/outgoing edge maps

Both implementations satisfy the same `Graph<String>` interface with complete abstraction functions, representation invariants, and safety from rep exposure documentation.

---

## Project Structure

```
E:\sc-lab13-adt\
├── .project                    # Eclipse project file
├── .classpath                  # Eclipse classpath (JavaSE-23, JUnit 5)
├── .settings/
│   └── org.eclipse.jdt.core.prefs  # Compiler settings (compliance 23)
├── .gitignore
├── README.md
├── src/
│   └── graph/
│       ├── Graph.java                    # Generic Graph<L> interface
│       ├── ConcreteEdgesGraph.java       # Edge-centric implementation + Edge class
│       ├── ConcreteVerticesGraph.java    # Vertex-centric implementation + Vertex class
│       └── Main.java                     # Demo runner
└── test/
    └── graph/
        ├── GraphStaticTest.java          # Tests for Graph.empty()
        ├── GraphInstanceTest.java        # Abstract test class for Graph<String>
        ├── ConcreteEdgesGraphTest.java   # ConcreteEdgesGraph + Edge specific tests
        └── ConcreteVerticesGraphTest.java # ConcreteVerticesGraph + Vertex specific tests
```

---

## Eclipse Import Instructions

1. Open **Eclipse IDE for Java Developers (2026-09)**
2. Select **File → Open Projects from File System...**
3. Click **Directory...** and select `E:\sc-lab13-adt`
4. Ensure **SC-Lab13-ADT** is checked and click **Finish**
5. The project should appear in Package Explorer with no errors (JDK 23, JUnit 5 configured)

---

## Running Tests

### From Eclipse (Recommended)
1. Right-click any test class in `test/graph/` → **Run As → JUnit Test**
2. All tests should pass with green bar
3. Run `GraphStaticTest`, `ConcreteEdgesGraphTest`, and `ConcreteVerticesGraphTest` separately

### From Command Line (with assertions enabled)
```powershell
# Compile
mkdir bin
javac -d bin -cp "src;test" src/graph/*.java test/graph/*.java

# Run tests (JUnit 5 console launcher needed)
# Download junit-platform-console-standalone-1.10.0.jar to a temp folder first
java -ea -jar junit-platform-console-standalone-1.10.0.jar --class-path bin --scan-class-path

# Or run Main demo
java -ea -cp bin graph.Main
```

**Important:** Always use `-ea` (enable assertions) so `checkRep()` runs on every operation!

---

## GitHub Repository

https://github.com/abdullahkhalid1a2b3c-wq/SC-Lab13-ADT

---

## Implementation Notes

- **JUnit 5** used throughout (`org.junit.jupiter.api.*`)
- **UTF-8 without BOM** encoding for all files
- **Assertions** used for representation invariant checking (`checkRep()`)
- **Defensive copying** prevents rep exposure in all public methods
- **Complete Javadoc** with AF, RI, and safety from rep exposure for all classes