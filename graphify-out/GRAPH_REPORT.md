# Graph Report - workspace/target-github-com-kaydence-dev-java-uuid-generator-git-baseline  (2026-07-01)

## Corpus Check
- 48 files · ~40,848 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 549 nodes · 1282 edges · 23 communities (20 shown, 3 thin omitted)
- Extraction: 87% EXTRACTED · 13% INFERRED · 0% AMBIGUOUS · INFERRED: 169 edges (avg confidence: 0.8)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- [[_COMMUNITY_Community 0|Community 0]]
- [[_COMMUNITY_Community 1|Community 1]]
- [[_COMMUNITY_Community 2|Community 2]]
- [[_COMMUNITY_Community 3|Community 3]]
- [[_COMMUNITY_Community 4|Community 4]]
- [[_COMMUNITY_Community 5|Community 5]]
- [[_COMMUNITY_Community 6|Community 6]]
- [[_COMMUNITY_Community 7|Community 7]]
- [[_COMMUNITY_Community 8|Community 8]]
- [[_COMMUNITY_Community 9|Community 9]]
- [[_COMMUNITY_Community 10|Community 10]]
- [[_COMMUNITY_Community 11|Community 11]]
- [[_COMMUNITY_Community 12|Community 12]]
- [[_COMMUNITY_Community 13|Community 13]]
- [[_COMMUNITY_Community 14|Community 14]]
- [[_COMMUNITY_Community 15|Community 15]]
- [[_COMMUNITY_Community 16|Community 16]]
- [[_COMMUNITY_Community 17|Community 17]]
- [[_COMMUNITY_Community 21|Community 21]]

## God Nodes (most connected - your core abstractions)
1. `EthernetAddress` - 56 edges
2. `EthernetAddressTest` - 36 edges
3. `UUIDTest` - 30 edges
4. `UUIDGeneratorTest` - 28 edges
5. `UUIDTimer` - 20 edges
6. `UUIDUtil` - 20 edges
7. `UUIDType` - 19 edges
8. `NameBasedGenerator` - 19 edges
9. `JugNoArgsTest` - 19 edges
10. `UUIDClock` - 17 edges

## Surprising Connections (you probably didn't know these)
- `TimeBasedGenerator` --references--> `EthernetAddress`  [EXTRACTED]
  src/main/java/com/fasterxml/uuid/impl/TimeBasedGenerator.java → src/main/java/com/fasterxml/uuid/EthernetAddress.java
- `TimeBasedReorderedGenerator` --references--> `EthernetAddress`  [EXTRACTED]
  src/main/java/com/fasterxml/uuid/impl/TimeBasedReorderedGenerator.java → src/main/java/com/fasterxml/uuid/EthernetAddress.java
- `Generators` --references--> `EthernetAddress`  [EXTRACTED]
  src/main/java/com/fasterxml/uuid/Generators.java → src/main/java/com/fasterxml/uuid/EthernetAddress.java
- `RandomBasedGenerator` --inherits--> `NoArgGenerator`  [EXTRACTED]
  src/main/java/com/fasterxml/uuid/impl/RandomBasedGenerator.java → src/main/java/com/fasterxml/uuid/NoArgGenerator.java
- `TimeBasedGenerator` --inherits--> `NoArgGenerator`  [EXTRACTED]
  src/main/java/com/fasterxml/uuid/impl/TimeBasedGenerator.java → src/main/java/com/fasterxml/uuid/NoArgGenerator.java

## Import Cycles
- None detected.

## Communities (23 total, 3 thin omitted)

### Community 0 - "Community 0"
Cohesion: 0.07
Nodes (13): Cloneable, Comparable, Serializable, NetworkInterface, Object, Override, Random, String (+5 more)

### Community 1 - "Community 1"
Cohesion: 0.08
Nodes (27): HashMap, Map, PrintStream, String, After, Before, ByteArrayOutputStream, List (+19 more)

### Community 2 - "Community 2"
Cohesion: 0.08
Nodes (11): Comparator, Override, UUID, String, Test, UUID, TestCase, SimpleGenerationTest (+3 more)

### Community 3 - "Community 3"
Cohesion: 0.08
Nodes (18): ByteBuffer, FileBasedTimestampSynchronizer, LockedFile, LockedFileTest, FileChannel, FileLock, RandomAccessFile, File (+10 more)

### Community 4 - "Community 4"
Cohesion: 0.08
Nodes (13): TimeBasedGenerator, TimeBasedReorderedGenerator, MessageDigest, Random, UUID, Override, UUID, Override (+5 more)

### Community 5 - "Community 5"
Cohesion: 0.12
Nodes (12): Collection, Exception, InetAddress, InetSocketAddress, List, NetworkInterface, String, Throwable (+4 more)

### Community 6 - "Community 6"
Cohesion: 0.09
Nodes (17): LazyRandom, TimeBasedEpochGenerator, TimeBasedEpochRandomGenerator, Lock, SecureRandom, Object, Consumer, Override (+9 more)

### Community 7 - "Community 7"
Cohesion: 0.18
Nodes (7): Object, Override, String, Test, UUID, ReverseOrderUUIDComparator, UUIDGeneratorTest

### Community 8 - "Community 8"
Cohesion: 0.14
Nodes (4): UUIDUtil, UUIDUtilTest, String, UUID

### Community 9 - "Community 9"
Cohesion: 0.13
Nodes (13): Charset, NameBasedGenerator, Reporting a Vulnerability, Security Policy, MessageDigest, Override, String, UUID (+5 more)

### Community 10 - "Community 10"
Cohesion: 0.18
Nodes (7): Long, Object, Override, String, Test, ReverseOrderUUIDTimerLongComparator, UUIDTimerTest

### Community 11 - "Community 11"
Cohesion: 0.19
Nodes (7): RandomBasedGenerator, MeasurePerformance, Override, Random, UUID, Object, String

### Community 12 - "Community 12"
Cohesion: 0.11
Nodes (18): Alternative JVM UUID generators, Compatibility, Constructing `java.util.UUID` values from String, byte[], Contributing, Converting `java.util.UUID` values into byte[], Downloads, Enterprise support, Generating UUIDs (+10 more)

### Community 13 - "Community 13"
Cohesion: 0.36
Nodes (4): BigInteger, TimeBasedEpochGeneratorTest, Consumer, UUID

### Community 14 - "Community 14"
Cohesion: 0.27
Nodes (6): Class, LoggerFacade, WrappedLogger, Logger, Object, String

### Community 15 - "Community 15"
Cohesion: 0.53
Nodes (3): File, String, MavenWrapperDownloader

## Knowledge Gaps
- **17 isolated node(s):** `com.fasterxml.uuid:java-uuid-generator`, `run.sh script`, `Supported UUID versions (1, 3, 4, 5, 6, 7)`, `Status`, `Third-party Dependencies by JUG` (+12 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **3 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `EthernetAddress` connect `Community 0` to `Community 4`, `Community 7`?**
  _High betweenness centrality (0.176) - this node is a cross-community bridge._
- **Why does `NameBasedGenerator` connect `Community 9` to `Community 1`, `Community 4`, `Community 14`, `Community 7`?**
  _High betweenness centrality (0.107) - this node is a cross-community bridge._
- **What connects `com.fasterxml.uuid:java-uuid-generator`, `run.sh script`, `Supported UUID versions (1, 3, 4, 5, 6, 7)` to the rest of the system?**
  _17 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Community 0` be split into smaller, more focused modules?**
  _Cohesion score 0.07242063492063493 - nodes in this community are weakly interconnected._
- **Should `Community 1` be split into smaller, more focused modules?**
  _Cohesion score 0.07864488808227466 - nodes in this community are weakly interconnected._
- **Should `Community 2` be split into smaller, more focused modules?**
  _Cohesion score 0.08326530612244898 - nodes in this community are weakly interconnected._
- **Should `Community 3` be split into smaller, more focused modules?**
  _Cohesion score 0.08325624421831637 - nodes in this community are weakly interconnected._