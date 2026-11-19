package com.epicshinobi.secforge.cybersec.exam.prep.data.local

import com.epicshinobi.secforge.cybersec.exam.prep.core.model.*

object DefaultContentProvider {

    fun getAllPacks(): List<ContentPackDto> = listOf(
        securityPlusPack(),
        aPlusPack(),
        networkPlusPack(),
        cysaPlusPack(),
        penTestPlusPack(),
        linuxPlusPack()
    )

    private fun qSingle(
        id: String,
        examId: String,
        domainId: String,
        obj: String,
        topic: String,
        stem: String,
        options: List<Pair<String, String>>,
        correctId: String,
        explanation: String,
        diff: Int = 2
    ) = QuestionSeedDto(
        id = id,
        examId = examId,
        domainId = domainId,
        objectiveCode = obj,
        topicTag = topic,
        stem = stem,
        payload = QuestionPayload.SingleChoice(
            options = options.map { AnswerOption(it.first, it.second) },
            correctOptionId = correctId
        ),
        explanation = explanation,
        difficultyLevel = diff
    )

    private fun securityPlusPack() = ContentPackDto(
        certification = Certification(
            id = "cert_comptia_secplus",
            vendor = "CompTIA",
            name = "CompTIA Security+ (SY0-701)",
            shortName = "Security+",
            description = "Threats, vulnerabilities, security architecture, operations, and governance.",
            version = "SY0-701",
            isActive = true
        ),
        blueprint = ExamBlueprint(
            id = "exam_sy0_701",
            certificationId = "cert_comptia_secplus",
            examCode = "SY0-701",
            title = "Security+ Exam Simulation",
            questionCount = 90,
            durationSeconds = 5400,
            passingScorePercent = 83,
            allowBackNavigation = true,
            disclaimer = "Independent preparation simulation by Epic Shinobi. Not affiliated with CompTIA."
        ),
        domains = listOf(
            DomainBlueprint("dom_sec_1", "exam_sy0_701", "1.0", "General Security Concepts", 12, 1),
            DomainBlueprint("dom_sec_2", "exam_sy0_701", "2.0", "Threats, Vulnerabilities, and Mitigations", 22, 2),
            DomainBlueprint("dom_sec_3", "exam_sy0_701", "3.0", "Security Architecture", 18, 3),
            DomainBlueprint("dom_sec_4", "exam_sy0_701", "4.0", "Security Operations", 28, 4),
            DomainBlueprint("dom_sec_5", "exam_sy0_701", "5.0", "Security Program Management", 20, 5)
        ),
        questions = listOf(
            qSingle(
                "q_sec_001", "exam_sy0_701", "dom_sec_1", "1.2", "Zero Trust Architecture",
                "A financial organization is migrating from a legacy perimeter firewall model to Zero Trust Architecture. Which control plane principle ensures every access request is evaluated dynamically regardless of network location?",
                listOf(
                    "a" to "Implicit trust based on internal RFC 1918 subnet membership",
                    "b" to "Continuous policy decision and enforcement per session",
                    "c" to "Static VLAN segmentation with perimeter VPN concentrators",
                    "d" to "MAC address filtering on core distribution switches"
                ),
                "b",
                "Zero Trust eliminates implicit trust based on network location; every session is continuously verified by the Policy Decision Point and Policy Enforcement Point."
            ),
            QuestionSeedDto(
                id = "q_sec_002",
                examId = "exam_sy0_701",
                domainId = "dom_sec_2",
                objectiveCode = "2.4",
                topicTag = "Application Vulnerabilities",
                stem = "A web application concatenates user search input directly into a SQL query string, allowing attackers to dump password hashes. Which TWO mitigations best remediate this vulnerability?",
                payload = QuestionPayload.MultipleResponse(
                    options = listOf(
                        AnswerOption("a", "Implement parameterized queries (prepared statements)"),
                        AnswerOption("b", "Encode output using HTML entity encoding"),
                        AnswerOption("c", "Enforce server-side input validation and least-privilege DB accounts"),
                        AnswerOption("d", "Enable Cross-Origin Resource Sharing (CORS) headers")
                    ),
                    correctOptionIds = listOf("a", "c"),
                    requiredSelections = 2
                ),
                explanation = "Parameterized queries separate SQL syntax from user input, and least-privilege DB accounts restrict blast radius.",
                difficultyLevel = 2
            ),
            QuestionSeedDto(
                id = "q_sec_003",
                examId = "exam_sy0_701",
                domainId = "dom_sec_3",
                objectiveCode = "3.2",
                topicTag = "Secure Ports & Protocols",
                stem = "Match each secure network service with its standard default TCP transport port.",
                payload = QuestionPayload.Matching(
                    pairs = listOf(
                        MatchPair("p1", "SSH (Secure Shell)", "TCP 22"),
                        MatchPair("p2", "LDAPS (LDAP over TLS)", "TCP 636"),
                        MatchPair("p3", "Syslog over TLS", "TCP 6514"),
                        MatchPair("p4", "HTTPS", "TCP 443")
                    )
                ),
                explanation = "SSH uses TCP 22, LDAPS uses TCP 636, Secure Syslog uses TCP 6514, and HTTPS uses TCP 443.",
                difficultyLevel = 1
            ),
            QuestionSeedDto(
                id = "q_sec_004",
                examId = "exam_sy0_701",
                domainId = "dom_sec_4",
                objectiveCode = "4.8",
                topicTag = "Incident Response Lifecycle",
                stem = "Arrange the NIST incident response lifecycle phases in the proper chronological order.",
                payload = QuestionPayload.Ordering(
                    items = listOf(
                        OrderingItem("step_3", "Containment, Eradication, and Recovery"),
                        OrderingItem("step_1", "Preparation"),
                        OrderingItem("step_4", "Post-Incident Activity (Lessons Learned)"),
                        OrderingItem("step_2", "Detection and Analysis")
                    ),
                    correctOrderIds = listOf("step_1", "step_2", "step_3", "step_4")
                ),
                explanation = "NIST SP 800-61 phases in order: Preparation -> Detection & Analysis -> Containment, Eradication & Recovery -> Post-Incident Activity.",
                difficultyLevel = 1
            ),
            qSingle(
                "q_sec_005", "exam_sy0_701", "dom_sec_5", "5.2", "Risk Management",
                "Upgrading legacy controllers costs $450,000 while the annualized loss expectancy (ALE) is $12,000. Leadership formally documents the risk without adding controls. Which strategy is this?",
                listOf("a" to "Risk transference", "b" to "Risk avoidance", "c" to "Risk acceptance", "d" to "Risk mitigation"),
                "c",
                "Risk acceptance is chosen when mitigation cost exceeds expected loss (ALE)."
            ),
            qSingle(
                "q_sec_006", "exam_sy0_701", "dom_sec_1", "1.4", "Cryptography & PKI",
                "Which cryptographic property ensures that a sender cannot later deny having signed and transmitted a digital message?",
                listOf("a" to "Confidentiality", "b" to "Non-repudiation", "c" to "Availability", "d" to "Obfuscation"),
                "b",
                "Digital signatures created with the sender's private key provide integrity, authentication, and non-repudiation.",
                1
            ),
            qSingle(
                "q_sec_007", "exam_sy0_701", "dom_sec_2", "2.2", "Social Engineering",
                "An attacker compromises a vendor's email thread and sends a fraudulent wire-transfer invoice specifically targeting the CFO. Which attack is this?",
                listOf("a" to "Business Email Compromise (BEC) / Whaling", "b" to "Watering hole attack", "c" to "Credential spraying", "d" to "DNS cache poisoning"),
                "a",
                "BEC/Whaling targets high-value executives with tailored financial fraud requests.",
                1
            ),
            qSingle(
                "q_sec_008", "exam_sy0_701", "dom_sec_3", "3.4", "Resilience & Recovery",
                "Which recovery metric defines the maximum tolerable amount of data loss measured in time before a disaster occurs?",
                listOf("a" to "Recovery Time Objective (RTO)", "b" to "Recovery Point Objective (RPO)", "c" to "Mean Time Between Failures (MTBF)", "d" to "Mean Time to Repair (MTTR)"),
                "b",
                "RPO determines backup frequency by defining how much data loss (in minutes/hours) the organization can sustain.",
                1
            ),
            qSingle(
                "q_sec_009", "exam_sy0_701", "dom_sec_4", "4.3", "Vulnerability Scanning",
                "Which type of vulnerability scan logs into target servers using read-only service accounts to inspect installed packages and registry settings accurately?",
                listOf("a" to "Credentialed (authenticated) scan", "b" to "Unauthenticated external port scan", "c" to "Passive packet sniffing", "d" to "OSINT domain enumeration"),
                "a",
                "Credentialed scans authenticate to hosts to inspect local patch levels and configurations with far fewer false negatives."
            ),
            qSingle(
                "q_sec_010", "exam_sy0_701", "dom_sec_5", "5.4", "Compliance & Privacy",
                "Under GDPR, which role determines the purposes and means of processing personal data?",
                listOf("a" to "Data Controller", "b" to "Data Processor", "c" to "Data Custodian", "d" to "System Steward"),
                "a",
                "The Data Controller decides why and how personal data is processed; a Data Processor processes data on the controller's behalf."
            )
        )
    )

    private fun aPlusPack() = ContentPackDto(
        certification = Certification(
            id = "cert_comptia_aplus",
            vendor = "CompTIA",
            name = "CompTIA A+ Core 1 & 2 (220-1101/1102)",
            shortName = "A+",
            description = "Hardware, networking, mobile devices, OS troubleshooting, and operational security.",
            version = "220-1101",
            isActive = true
        ),
        blueprint = ExamBlueprint(
            id = "exam_220_1101",
            certificationId = "cert_comptia_aplus",
            examCode = "220-1101",
            title = "A+ Core 1 & 2 Exam Simulation",
            questionCount = 90,
            durationSeconds = 5400,
            passingScorePercent = 75,
            allowBackNavigation = true,
            disclaimer = "Independent preparation simulation by Epic Shinobi. Not affiliated with CompTIA."
        ),
        domains = listOf(
            DomainBlueprint("dom_a_1", "exam_220_1101", "1.0", "Mobile Devices", 15, 1),
            DomainBlueprint("dom_a_2", "exam_220_1101", "2.0", "Networking", 20, 2),
            DomainBlueprint("dom_a_3", "exam_220_1101", "3.0", "Hardware", 25, 3),
            DomainBlueprint("dom_a_4", "exam_220_1101", "4.0", "Virtualization & Cloud", 11, 4),
            DomainBlueprint("dom_a_5", "exam_220_1101", "5.0", "Troubleshooting", 29, 5)
        ),
        questions = listOf(
            qSingle("q_aplus_001", "exam_220_1101", "dom_a_2", "2.4", "IP Addressing & APIPA",
                "A workstation cannot reach the internet and ipconfig reports an IPv4 address of 169.254.18.42. What is the most likely root cause?",
                listOf("a" to "The workstation failed to reach a DHCP server and self-assigned an APIPA address", "b" to "The DNS forwarder is blocking port 53", "c" to "IPv6 neighbor discovery is disabled", "d" to "The default gateway MAC address expired in ARP cache"),
                "a", "169.254.0.0/16 is Automatic Private IP Addressing (APIPA), assigned when a client cannot contact a DHCP server.", 1),
            qSingle("q_aplus_002", "exam_220_1101", "dom_a_3", "3.3", "RAID Fault Tolerance",
                "Which RAID level stripes data with distributed parity across at least three drives and tolerates a single drive failure?",
                listOf("a" to "RAID 0", "b" to "RAID 1", "c" to "RAID 5", "d" to "RAID 10"),
                "c", "RAID 5 requires at least 3 disks, uses block-level striping with distributed parity, and survives one disk failure.", 1),
            qSingle("q_aplus_003", "exam_220_1101", "dom_a_1", "1.2", "Laptop Display Hardware",
                "A laptop screen displays a very faint image that is barely visible under a flashlight, while an external monitor works normally. Which component has most likely failed?",
                listOf("a" to "Display backlight or inverter", "b" to "Wi-Fi antenna lead", "c" to "CMOS coin-cell battery", "d" to "Digitizer touchscreen cable"),
                "a", "A faint image visible under external light indicates the LCD panel is rendering pixels but the backlight is dead.", 1),
            qSingle("q_aplus_004", "exam_220_1101", "dom_a_3", "3.5", "Power Supplies",
                "A desktop computer randomly reboots under heavy 3D gaming load after upgrading to a high-end GPU. Which hardware upgrade should be performed first?",
                listOf("a" to "Install a higher-wattage PSU with dedicated PCIe 12V rails", "b" to "Replace the SATA data cable", "c" to "Disable XMP memory profiles", "d" to "Flash a legacy BIOS version"),
                "a", "Sudden reboots under GPU load point directly to insufficient PSU wattage or 12V rail overcurrent protection tripping.", 1),
            qSingle("q_aplus_005", "exam_220_1101", "dom_a_2", "2.1", "Network Ports",
                "Which protocol and port combination is used by RDP (Remote Desktop Protocol) by default?",
                listOf("a" to "TCP 3389", "b" to "UDP 161", "c" to "TCP 23", "d" to "TCP 445"),
                "a", "Microsoft Remote Desktop Protocol (RDP) listens on TCP/UDP port 3389.", 1),
            qSingle("q_aplus_006", "exam_220_1101", "dom_a_4", "4.1", "Cloud Service Models",
                "A company wants to deploy custom web code without managing the underlying OS patches, runtime, or server hardware. Which cloud model fits best?",
                listOf("a" to "PaaS (Platform as a Service)", "b" to "IaaS (Infrastructure as a Service)", "c" to "SaaS (Software as a Service)", "d" to "On-premises bare metal"),
                "a", "PaaS manages servers, OS, and runtime environments while the customer manages their application code and data.", 1),
            qSingle("q_aplus_007", "exam_220_1101", "dom_a_5", "5.1", "Troubleshooting Methodology",
                "According to the CompTIA troubleshooting methodology, what should a technician do IMMEDIATELY after establishing a theory of probable cause?",
                listOf("a" to "Test the theory to determine the cause", "b" to "Document findings, actions, and outcomes", "c" to "Verify full system functionality", "d" to "Establish a plan of action"),
                "a", "Step 3 is 'Test the theory to determine cause' before moving to Step 4 ('Establish a plan of action').", 1),
            qSingle("q_aplus_008", "exam_220_1101", "dom_a_3", "3.4", "Storage Interfaces",
                "Which storage form factor and protocol delivers the highest sequential throughput directly over PCIe lanes?",
                listOf("a" to "M.2 NVMe SSD", "b" to "2.5-inch SATA III SSD", "c" to "3.5-inch 7200 RPM HDD", "d" to "eMMC flash module"),
                "a", "M.2 NVMe drives communicate directly over PCIe lanes, bypassing legacy SATA 6 Gbps bottlenecks.", 1),
            qSingle("q_aplus_009", "exam_220_1101", "dom_a_2", "2.7", "Network Hardware",
                "Which device injects electrical power onto an Ethernet cable to power a ceiling-mounted wireless access point?",
                listOf("a" to "PoE Injector (802.3af/at)", "b" to "Patch panel", "c" to "Cable modem", "d" to "KVM switch"),
                "a", "Power over Ethernet (PoE) injectors or PoE switches supply DC power over twisted-pair Ethernet cabling.", 1),
            qSingle("q_aplus_010", "exam_220_1101", "dom_a_5", "5.4", "Printer Troubleshooting",
                "A laser printer produces pages where the toner smears easily when touched. Which component is failing?",
                listOf("a" to "Fuser assembly", "b" to "Pickup roller", "c" to "Separation pad", "d" to "Duplexer"),
                "a", "The fuser uses heat and pressure to bond toner permanently onto paper; a cold or failing fuser causes loose, smearing toner.", 1)
        )
    )

    private fun networkPlusPack() = ContentPackDto(
        certification = Certification(
            id = "cert_comptia_netplus",
            vendor = "CompTIA",
            name = "CompTIA Network+ (N10-009)",
            shortName = "Network+",
            description = "Networking concepts, routing, switching, wireless, security, and troubleshooting.",
            version = "N10-009",
            isActive = true
        ),
        blueprint = ExamBlueprint(
            id = "exam_n10_009",
            certificationId = "cert_comptia_netplus",
            examCode = "N10-009",
            title = "Network+ Exam Simulation",
            questionCount = 90,
            durationSeconds = 5400,
            passingScorePercent = 80,
            allowBackNavigation = true,
            disclaimer = "Independent preparation simulation by Epic Shinobi. Not affiliated with CompTIA."
        ),
        domains = listOf(
            DomainBlueprint("dom_net_1", "exam_n10_009", "1.0", "Networking Concepts", 23, 1),
            DomainBlueprint("dom_net_2", "exam_n10_009", "2.0", "Network Implementation", 20, 2),
            DomainBlueprint("dom_net_3", "exam_n10_009", "3.0", "Network Operations", 19, 3),
            DomainBlueprint("dom_net_4", "exam_n10_009", "4.0", "Network Security", 14, 4),
            DomainBlueprint("dom_net_5", "exam_n10_009", "5.0", "Network Troubleshooting", 24, 5)
        ),
        questions = listOf(
            qSingle("q_net_001", "exam_n10_009", "dom_net_1", "1.4", "Subnetting & CIDR",
                "How many usable host IPv4 addresses are available in a /26 subnet (255.255.255.192)?",
                listOf("a" to "30", "b" to "62", "c" to "64", "d" to "126"),
                "b", "A /26 mask leaves 6 host bits (2^6 = 64 total). Subtracting network and broadcast addresses yields 62 usable hosts."),
            qSingle("q_net_002", "exam_n10_009", "dom_net_2", "2.2", "VLAN Trunking",
                "Which IEEE standard tags Ethernet frames to carry multiple VLANs across a single switch-to-switch uplink?",
                listOf("a" to "IEEE 802.1Q", "b" to "IEEE 802.1X", "c" to "IEEE 802.3af", "d" to "IEEE 802.11ax"),
                "a", "802.1Q inserts a 4-byte VLAN tag into the Ethernet frame header for trunk links.", 1),
            qSingle("q_net_003", "exam_n10_009", "dom_net_1", "1.1", "OSI Model",
                "At which layer of the OSI model do IP routers make forwarding decisions based on logical IP addresses?",
                listOf("a" to "Layer 3 (Network)", "b" to "Layer 2 (Data Link)", "c" to "Layer 4 (Transport)", "d" to "Layer 1 (Physical)"),
                "a", "Routers operate at Layer 3 (Network) using IP packets and routing tables.", 1),
            qSingle("q_net_004", "exam_n10_009", "dom_net_2", "2.3", "Routing Protocols",
                "Which dynamic routing protocol uses Dijkstra's Shortest Path First (SPF) algorithm and link-state advertisements?",
                listOf("a" to "OSPF", "b" to "RIPv2", "c" to "BGP", "d" to "Static routing"),
                "a", "OSPF (Open Shortest Path First) is an interior link-state routing protocol using SPF."),
            qSingle("q_net_005", "exam_n10_009", "dom_net_5", "5.3", "Spanning Tree & Loops",
                "After a technician connects a patch cable between two ports on the same unmanaged switch, network traffic halts due to a broadcast storm. Which protocol prevents this on managed switches?",
                listOf("a" to "STP / RSTP (IEEE 802.1D / 802.1w)", "b" to "DHCP Snooping", "c" to "LLDP", "d" to "NTP"),
                "a", "Spanning Tree Protocol (STP/RSTP) detects Layer 2 switching loops and blocks redundant paths.", 1),
            qSingle("q_net_006", "exam_n10_009", "dom_net_3", "3.2", "DNS Records",
                "Which DNS record type maps a hostname alias (such as www.example.com) to another canonical domain name?",
                listOf("a" to "CNAME", "b" to "MX", "c" to "PTR", "d" to "AAAA"),
                "a", "A CNAME (Canonical Name) record aliases one domain name to another.", 1),
            qSingle("q_net_007", "exam_n10_009", "dom_net_4", "4.2", "Port Security",
                "Which switch security feature prevents rogue DHCP servers from handing out malicious default gateways to clients?",
                listOf("a" to "DHCP Snooping", "b" to "Port Mirroring (SPAN)", "c" to "Jumbo Frames", "d" to "Split Horizon"),
                "a", "DHCP Snooping blocks DHCP Offer/ACK messages on untrusted switch ports."),
            qSingle("q_net_008", "exam_n10_009", "dom_net_5", "5.2", "CLI Diagnostic Tools",
                "Which command-line tool displays each Layer 3 router hop and round-trip latency along the path to a remote host?",
                listOf("a" to "traceroute / tracert", "b" to "arp -a", "c" to "nbtstat", "d" to "hostname"),
                "a", "traceroute (Linux/macOS) and tracert (Windows) increment IP TTL values to map every router hop.", 1)
        )
    )

    private fun cysaPlusPack() = ContentPackDto(
        certification = Certification(
            id = "cert_comptia_cysa",
            vendor = "CompTIA",
            name = "CompTIA CySA+ (CS0-003)",
            shortName = "CySA+",
            description = "Security operations, threat hunting, vulnerability management, and incident response.",
            version = "CS0-003",
            isActive = true
        ),
        blueprint = ExamBlueprint(
            id = "exam_cs0_003",
            certificationId = "cert_comptia_cysa",
            examCode = "CS0-003",
            title = "CySA+ Analyst Simulation",
            questionCount = 85,
            durationSeconds = 9900,
            passingScorePercent = 83,
            allowBackNavigation = true,
            disclaimer = "Independent preparation simulation by Epic Shinobi. Not affiliated with CompTIA."
        ),
        domains = listOf(
            DomainBlueprint("dom_cysa_1", "exam_cs0_003", "1.0", "Security Operations", 33, 1),
            DomainBlueprint("dom_cysa_2", "exam_cs0_003", "2.0", "Vulnerability Management", 30, 2),
            DomainBlueprint("dom_cysa_3", "exam_cs0_003", "3.0", "Incident Response", 20, 3),
            DomainBlueprint("dom_cysa_4", "exam_cs0_003", "4.0", "Reporting & Communication", 17, 4)
        ),
        questions = listOf(
            qSingle("q_cysa_001", "exam_cs0_003", "dom_cysa_2", "2.2", "CVSS Prioritization",
                "A SOC analyst must prioritize patching two servers with CVSS 9.8 vulnerabilities. Server A is an internet-facing payment gateway; Server B is an air-gapped lab test VM. Which factor drives prioritizing Server A first?",
                listOf("a" to "Asset criticality and external attack surface exposure", "b" to "Alphabetical hostname ordering", "c" to "BIOS firmware build date", "d" to "Local disk fragmentation percentage"),
                "a", "Risk-based vulnerability management weighs asset criticality, internet exposure, and active exploitation alongside CVSS."),
            qSingle("q_cysa_002", "exam_cs0_003", "dom_cysa_1", "1.3", "Threat Hunting & MITRE ATT&CK",
                "An EDR alert shows winword.exe spawning powershell.exe -enc ... which then queries Active Directory via nltest. Which MITRE ATT&CK tactic describes nltest enumerating domain trusts?",
                listOf("a" to "Discovery", "b" to "Exfiltration", "c" to "Resource Development", "d" to "Impact"),
                "a", "Enumerating Active Directory domains, trusts, and accounts falls under the MITRE ATT&CK Discovery tactic."),
            qSingle("q_cysa_003", "exam_cs0_003", "dom_cysa_3", "3.2", "Digital Forensics Order of Volatility",
                "During live incident response on a compromised Linux server, which evidence source must be collected FIRST due to highest volatility?",
                listOf("a" to "RAM memory dump and active network sockets", "b" to "Archival backup tapes", "c" to "NVMe SSD disk image", "d" to "Printed firewall change logs"),
                "a", "Per RFC 3227, CPU registers, RAM, and active network state vanish immediately upon reboot and must be acquired before disk images."),
            qSingle("q_cysa_004", "exam_cs0_003", "dom_cysa_1", "1.2", "YARA & Sigma Rules",
                "Which open-source rule format is vendor-agnostic and specifically designed to write portable SIEM detection signatures across log sources?",
                listOf("a" to "Sigma", "b" to "YARA", "c" to "STIX/TAXII", "d" to "OpenSCAP"),
                "a", "Sigma is the generic signature format for SIEM log events; YARA is used primarily for malware file/memory pattern matching."),
            qSingle("q_cysa_005", "exam_cs0_003", "dom_cysa_4", "4.1", "SOC Metrics",
                "Which metric measures the average elapsed time between when a security incident begins and when SOC analysts first detect it?",
                listOf("a" to "MTTD (Mean Time to Detect)", "b" to "MTTR (Mean Time to Respond/Recover)", "c" to "RPO (Recovery Point Objective)", "d" to "SLE (Single Loss Expectancy)"),
                "a", "Mean Time to Detect (MTTD) measures detection speed; MTTR measures containment and remediation speed.", 1)
        )
    )

    private fun penTestPlusPack() = ContentPackDto(
        certification = Certification(
            id = "cert_comptia_pentest",
            vendor = "CompTIA",
            name = "CompTIA PenTest+ (PT0-002)",
            shortName = "PenTest+",
            description = "Authorized penetration testing, scoping, reconnaissance, exploitation, and reporting.",
            version = "PT0-002",
            isActive = true
        ),
        blueprint = ExamBlueprint(
            id = "exam_pt0_002",
            certificationId = "cert_comptia_pentest",
            examCode = "PT0-002",
            title = "PenTest+ Exam Simulation",
            questionCount = 85,
            durationSeconds = 9900,
            passingScorePercent = 83,
            allowBackNavigation = true,
            disclaimer = "Independent preparation simulation by Epic Shinobi. Not affiliated with CompTIA."
        ),
        domains = listOf(
            DomainBlueprint("dom_pt_1", "exam_pt0_002", "1.0", "Planning and Scoping", 14, 1),
            DomainBlueprint("dom_pt_2", "exam_pt0_002", "2.0", "Information Gathering", 22, 2),
            DomainBlueprint("dom_pt_3", "exam_pt0_002", "3.0", "Attacks and Exploits", 30, 3),
            DomainBlueprint("dom_pt_4", "exam_pt0_002", "4.0", "Reporting & Communication", 18, 4),
            DomainBlueprint("dom_pt_5", "exam_pt0_002", "5.0", "Tools & Code Analysis", 16, 5)
        ),
        questions = listOf(
            qSingle("q_pt_001", "exam_pt0_002", "dom_pt_1", "1.1", "Rules of Engagement",
                "During an authorized penetration test, a tester discovers an active ransomware binary already staged on a client file server. What should the tester do immediately?",
                listOf("a" to "Pause testing on that host and immediately notify the designated client emergency contact", "b" to "Delete the binary to protect the client without telling them", "c" to "Continue exploiting adjacent domain controllers", "d" to "Post the sample hash on social media"),
                "a", "Discovering an active real-world compromise requires immediate escalation per the Rules of Engagement without altering evidence."),
            qSingle("q_pt_002", "exam_pt0_002", "dom_pt_2", "2.3", "Nmap Scanning",
                "Which Nmap flag performs a TCP SYN (half-open) stealth scan combined with service version detection?",
                listOf("a" to "nmap -sS -sV <target>", "b" to "nmap -sn -PE <target>", "c" to "nmap -sU -O <target>", "d" to "nmap -sL <target>"),
                "a", "-sS initiates a TCP SYN scan and -sV probes open ports to determine service and version info.", 1),
            qSingle("q_pt_003", "exam_pt0_002", "dom_pt_3", "3.4", "Active Directory Attacks",
                "A pentester requests TGS tickets for service accounts with SPNs set and cracks them offline to recover plaintext passwords. What is this attack called?",
                listOf("a" to "Kerberoasting", "b" to "Pass-the-Hash", "c" to "ARP Spoofing", "d" to "Golden Ticket"),
                "a", "Kerberoasting extracts TGS tickets encrypted with an SPN account's NTLM hash for offline cracking."),
            qSingle("q_pt_004", "exam_pt0_002", "dom_pt_3", "3.2", "Web Exploitation",
                "A web application allows an authenticated user to view /api/invoices/1042 and simply changing the URL to /api/invoices/1043 returns another customer's invoice. Which vulnerability is this?",
                listOf("a" to "IDOR (Insecure Direct Object Reference)", "b" to "DOM-based XSS", "c" to "Server-Side Request Forgery (SSRF)", "d" to "Clickjacking"),
                "a", "IDOR occurs when an application exposes direct object identifiers without verifying object-level authorization.", 1),
            qSingle("q_pt_005", "exam_pt0_002", "dom_pt_4", "4.3", "Post-Engagement Cleanup",
                "Which action MUST be completed during the post-engagement cleanup phase of a penetration test?",
                listOf("a" to "Remove all web shells, temporary test accounts, and uploaded payloads", "b" to "Leave backdoor accounts active for next year's retest", "c" to "Publish raw vulnerability scan outputs publicly", "d" to "Disable the client's WAF permanently"),
                "a", "Clean-up restores target systems to their pre-test state by removing all tester artifacts and accounts.", 1)
        )
    )

    private fun linuxPlusPack() = ContentPackDto(
        certification = Certification(
            id = "cert_comptia_linux",
            vendor = "CompTIA",
            name = "CompTIA Linux+ (XK0-005)",
            shortName = "Linux+",
            description = "Linux system administration, permissions, systemd, networking, scripting, and hardening.",
            version = "XK0-005",
            isActive = true
        ),
        blueprint = ExamBlueprint(
            id = "exam_xk0_005",
            certificationId = "cert_comptia_linux",
            examCode = "XK0-005",
            title = "Linux+ Exam Simulation",
            questionCount = 90,
            durationSeconds = 5400,
            passingScorePercent = 80,
            allowBackNavigation = true,
            disclaimer = "Independent preparation simulation by Epic Shinobi. Not affiliated with CompTIA."
        ),
        domains = listOf(
            DomainBlueprint("dom_lx_1", "exam_xk0_005", "1.0", "System Management", 32, 1),
            DomainBlueprint("dom_lx_2", "exam_xk0_005", "2.0", "Security", 21, 2),
            DomainBlueprint("dom_lx_3", "exam_xk0_005", "3.0", "Scripting & Containers", 19, 3),
            DomainBlueprint("dom_lx_4", "exam_xk0_005", "4.0", "Troubleshooting", 28, 4)
        ),
        questions = listOf(
            qSingle("q_lx_001", "exam_xk0_005", "dom_lx_2", "2.1", "File Permissions",
                "An administrator runs chmod 640 /etc/app/secrets.conf. What permissions are granted to the file owner, group, and others?",
                listOf("a" to "Owner: read/write; Group: read-only; Others: no access", "b" to "Owner: read/write/execute; Group: read/write; Others: read-only", "c" to "Owner: read-only; Group: read/write; Others: no access", "d" to "Owner: read/write; Group: no access; Others: read-only"),
                "a", "Octal 6 = rw- (owner), 4 = r-- (group), 0 = --- (others).", 1),
            qSingle("q_lx_002", "exam_xk0_005", "dom_lx_1", "1.4", "Systemd Services",
                "Which command starts the sshd systemd unit immediately AND configures it to start automatically at boot?",
                listOf("a" to "systemctl enable --now sshd", "b" to "systemctl reload sshd", "c" to "systemctl mask sshd", "d" to "systemctl status sshd"),
                "a", "systemctl enable --now enables the unit symlinks for boot and starts the service immediately.", 1),
            qSingle("q_lx_003", "exam_xk0_005", "dom_lx_4", "4.2", "Storage & Inodes",
                "A Linux server reports No space left on device when creating small log files, even though df -h shows 40% free disk space. Which command confirms inode exhaustion?",
                listOf("a" to "df -i", "b" to "free -m", "c" to "lsblk -f", "d" to "uname -a"),
                "a", "df -i displays inode usage per filesystem; millions of tiny files can exhaust inodes before blocks fill up."),
            qSingle("q_lx_004", "exam_xk0_005", "dom_lx_2", "2.3", "Mandatory Access Control",
                "Which command temporarily sets SELinux to Permissive mode without rebooting so denied actions are logged rather than blocked?",
                listOf("a" to "setenforce 0", "b" to "getenforce 1", "c" to "chcon -R", "d" to "visudo"),
                "a", "setenforce 0 switches SELinux from Enforcing to Permissive mode at runtime."),
            qSingle("q_lx_005", "exam_xk0_005", "dom_lx_3", "3.1", "Bash Scripting",
                "In a Bash script, which special variable stores the exit status code of the most recently executed foreground command?",
                listOf("a" to "$?", "b" to "$$", "c" to "$#", "d" to "$0"),
                "a", "$? holds the exit code (0 for success, non-zero for error) of the previous command.", 1)
        )
    )
}
