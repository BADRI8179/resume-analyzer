package com.resumeanalyzer.config;

import com.resumeanalyzer.entity.RoleKeyword;
import com.resumeanalyzer.repository.RoleKeywordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Seeds a curated keyword bank per role so the keyword-match score has something
 * to compare against out of the box. Seeding is per-role and additive: re-running
 * this on an existing database only inserts roles that aren't already present,
 * so expanding this list in a future update still reaches existing databases.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final RoleKeywordRepository roleKeywordRepository;

    private static final Map<String, List<String>> SEED_KEYWORDS = Map.ofEntries(
            Map.entry("Backend Developer", List.of(
                    "java", "spring boot", "rest api", "sql", "mysql", "microservices",
                    "docker", "git", "unit testing", "hibernate", "jpa", "authentication"
            )),
            Map.entry("Frontend Developer", List.of(
                    "javascript", "react", "html", "css", "typescript", "responsive design",
                    "redux", "webpack", "accessibility", "rest api", "git", "tailwind"
            )),
            Map.entry("Full Stack Developer", List.of(
                    "javascript", "java", "react", "spring boot", "sql", "rest api",
                    "docker", "git", "ci/cd", "authentication", "html", "css"
            )),
            Map.entry("Software Engineer", List.of(
                    "java", "python", "data structures", "algorithms", "git", "rest api",
                    "sql", "unit testing", "debugging", "object-oriented programming", "agile"
            )),
            Map.entry("Data Analyst", List.of(
                    "sql", "python", "excel", "tableau", "power bi", "data visualization",
                    "statistics", "etl", "reporting", "dashboards"
            )),
            Map.entry("Data Scientist", List.of(
                    "python", "machine learning", "pandas", "numpy", "sql", "statistics",
                    "scikit-learn", "data visualization", "deep learning", "jupyter"
            )),
            Map.entry("Machine Learning Engineer", List.of(
                    "python", "machine learning", "tensorflow", "pytorch", "deep learning",
                    "model deployment", "mlops", "sql", "docker", "data pipelines"
            )),
            Map.entry("DevOps Engineer", List.of(
                    "docker", "kubernetes", "ci/cd", "aws", "terraform", "jenkins",
                    "linux", "bash", "monitoring", "git"
            )),
            Map.entry("Cloud Engineer", List.of(
                    "aws", "azure", "gcp", "terraform", "docker", "kubernetes",
                    "networking", "linux", "ci/cd", "infrastructure as code"
            )),
            Map.entry("QA Engineer", List.of(
                    "test automation", "selenium", "manual testing", "test cases", "junit",
                    "regression testing", "bug tracking", "agile", "postman", "sql"
            )),
            Map.entry("Mobile Developer", List.of(
                    "android", "kotlin", "swift", "ios", "react native", "flutter",
                    "rest api", "git", "mobile ui", "app store deployment"
            )),
            Map.entry("Database Administrator", List.of(
                    "sql", "mysql", "postgresql", "database design", "indexing", "backup and recovery",
                    "query optimization", "replication", "database security", "oracle"
            )),
            Map.entry("Systems Administrator", List.of(
                    "linux", "windows server", "networking", "active directory", "bash",
                    "troubleshooting", "virtualization", "backup and recovery", "monitoring", "security"
            )),
            Map.entry("Network Engineer", List.of(
                    "lan/wan", "tcp/ip", "routing", "switching", "firewalls", "vpn",
                    "network troubleshooting", "cisco", "dns", "network security"
            )),
            Map.entry("IT Technician", List.of(
                    "hardware troubleshooting", "software installation", "technical support",
                    "operating systems", "networking fundamentals", "customer service",
                    "ticketing systems", "peripheral devices", "system maintenance", "windows"
            )),
            Map.entry("IT Support", List.of(
                    "technical support", "troubleshooting", "help desk", "customer service",
                    "ticketing systems", "hardware troubleshooting", "software installation",
                    "operating systems", "networking fundamentals", "remote support"
            )),
            Map.entry("Cybersecurity Analyst", List.of(
                    "network security", "vulnerability assessment", "siem", "incident response",
                    "firewalls", "penetration testing", "risk assessment", "compliance", "encryption"
            )),
            Map.entry("Business Analyst", List.of(
                    "requirements gathering", "sql", "stakeholder management", "process improvement",
                    "data analysis", "documentation", "agile", "excel", "reporting"
            )),
            Map.entry("Product Manager", List.of(
                    "roadmapping", "stakeholder management", "agile", "user research", "prioritization",
                    "product strategy", "analytics", "cross-functional collaboration", "a/b testing"
            )),
            Map.entry("UI/UX Designer", List.of(
                    "figma", "wireframing", "user research", "prototyping", "usability testing",
                    "design systems", "responsive design", "accessibility", "user flows"
            )),

            // --- Additional IT / tech roles ---
            Map.entry("Site Reliability Engineer", List.of(
                    "kubernetes", "monitoring", "incident response", "on-call", "sla",
                    "automation", "terraform", "linux", "observability", "chaos engineering"
            )),
            Map.entry("Data Engineer", List.of(
                    "python", "sql", "etl", "spark", "airflow",
                    "data pipelines", "data warehousing", "kafka", "aws", "big data"
            )),
            Map.entry("Cloud Architect", List.of(
                    "aws", "azure", "gcp", "solution design", "scalability",
                    "cost optimization", "security architecture", "disaster recovery", "terraform", "microservices"
            )),
            Map.entry("Security Engineer", List.of(
                    "network security", "vulnerability management", "siem", "incident response", "encryption",
                    "firewalls", "penetration testing", "compliance", "cloud security", "iam"
            )),
            Map.entry("Penetration Tester", List.of(
                    "ethical hacking", "vulnerability assessment", "burp suite", "metasploit", "owasp",
                    "network security", "exploit development", "reporting", "kali linux", "social engineering"
            )),
            Map.entry("Java Developer", List.of(
                    "java", "spring boot", "hibernate", "rest api", "sql",
                    "maven", "junit", "multithreading", "design patterns", "microservices"
            )),
            Map.entry("Python Developer", List.of(
                    "python", "django", "flask", "rest api", "sql",
                    "pandas", "unit testing", "git", "orm", "api integration"
            )),
            Map.entry(".NET Developer", List.of(
                    "c#", ".net core", "asp.net", "sql server", "entity framework",
                    "rest api", "azure", "mvc", "unit testing", "visual studio"
            )),
            Map.entry("PHP Developer", List.of(
                    "php", "laravel", "mysql", "wordpress", "rest api",
                    "html", "css", "javascript", "composer", "git"
            )),
            Map.entry("iOS Developer", List.of(
                    "swift", "xcode", "ios sdk", "uikit", "swiftui",
                    "core data", "rest api", "app store deployment", "git", "mvvm"
            )),
            Map.entry("Android Developer", List.of(
                    "kotlin", "android sdk", "java", "android studio", "rest api",
                    "room database", "mvvm", "jetpack compose", "git", "play store deployment"
            )),
            Map.entry("Web Developer", List.of(
                    "html", "css", "javascript", "responsive design", "rest api",
                    "git", "wordpress", "seo basics", "cross-browser compatibility", "web accessibility"
            )),
            Map.entry("Game Developer", List.of(
                    "unity", "c#", "unreal engine", "game design", "3d graphics",
                    "physics engines", "multiplayer networking", "git", "c++", "game optimization"
            )),
            Map.entry("Embedded Systems Engineer", List.of(
                    "c", "c++", "microcontrollers", "rtos", "firmware",
                    "embedded linux", "debugging", "uart/spi/i2c", "circuit design", "arduino"
            )),
            Map.entry("Blockchain Developer", List.of(
                    "solidity", "ethereum", "smart contracts", "web3", "cryptography",
                    "blockchain architecture", "truffle", "decentralized applications", "node.js", "git"
            )),
            Map.entry("Technical Writer", List.of(
                    "documentation", "api documentation", "markdown", "technical communication", "content strategy",
                    "style guides", "user guides", "confluence", "editing", "git"
            )),
            Map.entry("Solutions Architect", List.of(
                    "system design", "cloud architecture", "integration patterns", "scalability", "stakeholder management",
                    "technical leadership", "aws", "microservices", "api design", "cost optimization"
            )),
            Map.entry("Scrum Master", List.of(
                    "agile", "scrum", "sprint planning", "jira", "stakeholder management",
                    "team facilitation", "retrospectives", "kanban", "servant leadership", "conflict resolution"
            )),
            Map.entry("IT Project Manager", List.of(
                    "project planning", "agile", "risk management", "stakeholder management", "budgeting",
                    "resource allocation", "jira", "ms project", "scope management", "reporting"
            )),
            Map.entry("Salesforce Developer", List.of(
                    "apex", "visualforce", "salesforce lightning", "soql", "salesforce integration",
                    "triggers", "salesforce administration", "rest api", "git", "crm"
            )),
            Map.entry("Business Intelligence Developer", List.of(
                    "sql", "power bi", "tableau", "etl", "data warehousing",
                    "dax", "data modeling", "reporting", "ssrs", "dashboards"
            )),
            Map.entry("Automation Test Engineer", List.of(
                    "selenium", "test automation", "java", "python", "cucumber",
                    "ci/cd", "api testing", "junit", "testng", "jenkins"
            )),
            Map.entry("Network Administrator", List.of(
                    "networking", "tcp/ip", "cisco", "firewalls", "vpn",
                    "active directory", "dns", "dhcp", "network monitoring", "troubleshooting"
            )),
            Map.entry("AI Engineer", List.of(
                    "python", "machine learning", "deep learning", "nlp", "tensorflow",
                    "pytorch", "model deployment", "mlops", "computer vision", "data preprocessing"
            )),
            Map.entry("Computer Vision Engineer", List.of(
                    "python", "opencv", "deep learning", "image processing", "tensorflow",
                    "pytorch", "object detection", "cnn", "model optimization", "data annotation"
            )),
            Map.entry("Platform Engineer", List.of(
                    "kubernetes", "docker", "ci/cd", "infrastructure as code", "terraform",
                    "cloud platforms", "automation", "monitoring", "linux", "microservices"
            )),
            Map.entry("IT Auditor", List.of(
                    "risk assessment", "compliance", "sox", "it controls", "audit reporting",
                    "security frameworks", "gap analysis", "iso 27001", "data privacy", "internal controls"
            )),
            Map.entry("Technical Support Engineer", List.of(
                    "troubleshooting", "customer support", "ticketing systems", "technical documentation", "remote support",
                    "networking fundamentals", "software diagnostics", "escalation management", "sla", "communication"
            )),
            Map.entry("Systems Analyst", List.of(
                    "requirements analysis", "system design", "business process modeling", "sql", "documentation",
                    "stakeholder management", "testing", "uml", "workflow analysis", "gap analysis"
            )),
            Map.entry("Release Engineer", List.of(
                    "ci/cd", "jenkins", "version control", "build automation", "deployment pipelines",
                    "docker", "release management", "git", "scripting", "monitoring"
            )),

            // --- Non-IT roles ---
            Map.entry("Accountant", List.of(
                    "accounting", "financial reporting", "gaap", "reconciliation", "accounts payable",
                    "accounts receivable", "tax preparation", "excel", "quickbooks", "auditing"
            )),
            Map.entry("Financial Analyst", List.of(
                    "financial modeling", "forecasting", "excel", "valuation", "budgeting",
                    "variance analysis", "financial reporting", "powerpoint", "data analysis", "kpi tracking"
            )),
            Map.entry("Auditor", List.of(
                    "internal audit", "risk assessment", "compliance", "financial statements", "audit reporting",
                    "sox", "gaap", "sampling", "internal controls", "documentation"
            )),
            Map.entry("Sales Representative", List.of(
                    "sales", "lead generation", "crm", "negotiation", "customer relationship management",
                    "cold calling", "sales targets", "prospecting", "account management", "closing deals"
            )),
            Map.entry("Marketing Manager", List.of(
                    "marketing strategy", "campaign management", "brand management", "market research", "budget management",
                    "digital marketing", "team leadership", "analytics", "cross-functional collaboration", "product marketing"
            )),
            Map.entry("Digital Marketing Specialist", List.of(
                    "seo", "sem", "google ads", "social media marketing", "content marketing",
                    "email marketing", "google analytics", "ppc", "conversion optimization", "marketing automation"
            )),
            Map.entry("SEO Specialist", List.of(
                    "seo", "keyword research", "google analytics", "on-page optimization", "link building",
                    "technical seo", "content optimization", "google search console", "competitor analysis", "seo audits"
            )),
            Map.entry("Content Writer", List.of(
                    "content writing", "copywriting", "seo writing", "editing", "content strategy",
                    "wordpress", "research", "storytelling", "proofreading", "content calendars"
            )),
            Map.entry("Social Media Manager", List.of(
                    "social media strategy", "content creation", "community management", "analytics", "hootsuite",
                    "instagram", "facebook ads", "engagement", "brand voice", "campaign management"
            )),
            Map.entry("HR Manager", List.of(
                    "human resources", "recruitment", "employee relations", "performance management", "hr policies",
                    "onboarding", "compliance", "compensation", "hris", "conflict resolution"
            )),
            Map.entry("Recruiter", List.of(
                    "talent acquisition", "sourcing", "interviewing", "applicant tracking systems", "linkedin recruiting",
                    "candidate screening", "onboarding", "employer branding", "negotiation", "job postings"
            )),
            Map.entry("Operations Manager", List.of(
                    "operations management", "process improvement", "team leadership", "budgeting", "kpi tracking",
                    "supply chain", "vendor management", "project management", "resource planning", "quality control"
            )),
            Map.entry("Project Manager", List.of(
                    "project planning", "risk management", "stakeholder management", "budgeting", "agile",
                    "waterfall", "resource allocation", "ms project", "scope management", "reporting"
            )),
            Map.entry("Supply Chain Manager", List.of(
                    "supply chain management", "logistics", "inventory management", "procurement", "vendor management",
                    "demand planning", "erp systems", "cost reduction", "forecasting", "distribution"
            )),
            Map.entry("Logistics Coordinator", List.of(
                    "logistics", "shipping", "inventory management", "supply chain", "order fulfillment",
                    "warehouse management", "transportation", "erp systems", "scheduling", "vendor coordination"
            )),
            Map.entry("Registered Nurse", List.of(
                    "patient care", "clinical assessment", "medication administration", "ehr", "care planning",
                    "vital signs monitoring", "patient education", "infection control", "hipaa", "emergency response"
            )),
            Map.entry("Medical Assistant", List.of(
                    "patient care", "vital signs", "medical records", "ehr", "scheduling",
                    "phlebotomy", "clinical procedures", "hipaa", "insurance verification", "patient intake"
            )),
            Map.entry("Teacher", List.of(
                    "curriculum development", "lesson planning", "classroom management", "student assessment", "differentiated instruction",
                    "parent communication", "educational technology", "iep", "student engagement", "grading"
            )),
            Map.entry("Paralegal", List.of(
                    "legal research", "document drafting", "case management", "litigation support", "legal writing",
                    "discovery", "filing", "contract review", "westlaw", "client communication"
            )),
            Map.entry("Graphic Designer", List.of(
                    "adobe photoshop", "adobe illustrator", "adobe indesign", "typography", "branding",
                    "layout design", "ui design", "color theory", "print design", "creative direction"
            )),
            Map.entry("Video Editor", List.of(
                    "adobe premiere pro", "final cut pro", "video editing", "color grading", "motion graphics",
                    "storytelling", "after effects", "audio editing", "video production", "storyboarding"
            )),
            Map.entry("Mechanical Engineer", List.of(
                    "solidworks", "autocad", "mechanical design", "cad", "fea",
                    "manufacturing processes", "gd&t", "prototyping", "product design", "thermodynamics"
            )),
            Map.entry("Civil Engineer", List.of(
                    "autocad", "structural analysis", "civil 3d", "project management", "construction management",
                    "site planning", "surveying", "building codes", "geotechnical engineering", "cost estimation"
            )),
            Map.entry("Electrical Engineer", List.of(
                    "circuit design", "pcb design", "autocad electrical", "power systems", "matlab",
                    "embedded systems", "electrical schematics", "testing", "plc programming", "control systems"
            )),
            Map.entry("Real Estate Agent", List.of(
                    "real estate sales", "property listings", "client relationship management", "negotiation", "market analysis",
                    "mls", "contract negotiation", "property showings", "lead generation", "closing transactions"
            )),
            Map.entry("Customer Service Representative", List.of(
                    "customer service", "communication", "conflict resolution", "crm", "ticketing systems",
                    "problem solving", "product knowledge", "call handling", "customer satisfaction", "escalation management"
            )),
            Map.entry("Event Planner", List.of(
                    "event planning", "vendor management", "budgeting", "logistics coordination", "client relations",
                    "negotiation", "project management", "marketing", "venue management", "timeline management"
            )),
            Map.entry("Interior Designer", List.of(
                    "space planning", "autocad", "sketchup", "color theory", "material selection",
                    "furniture design", "client consultation", "3d rendering", "project management", "building codes"
            )),
            Map.entry("Chef", List.of(
                    "menu planning", "food preparation", "kitchen management", "food safety", "inventory management",
                    "culinary techniques", "cost control", "staff supervision", "recipe development", "plating"
            )),
            Map.entry("Compliance Officer", List.of(
                    "regulatory compliance", "risk assessment", "policy development", "audit", "internal controls",
                    "reporting", "training", "investigations", "data privacy", "documentation"
            ))
    );

    @Override
    public void run(String... args) {
        // Per-role, not all-or-nothing: only skip a role if it specifically already
        // has keywords. This means expanding SEED_KEYWORDS in future updates actually
        // reaches existing databases instead of being silently skipped forever because
        // the table already had rows from an older, smaller version of this list.
        List<String> newlySeeded = new ArrayList<>();

        SEED_KEYWORDS.forEach((role, keywords) -> {
            if (!roleKeywordRepository.findByRoleIgnoreCase(role).isEmpty()) {
                return;
            }
            keywords.forEach(keyword ->
                    roleKeywordRepository.save(
                            RoleKeyword.builder()
                                    .role(role)
                                    .keyword(keyword)
                                    .build()
                    )
            );
            newlySeeded.add(role);
        });

        if (newlySeeded.isEmpty()) {
            log.info("Keyword bank up to date - all {} seeded roles already present.", SEED_KEYWORDS.size());
        } else {
            log.info("Seeded keyword banks for {} new role(s): {}", newlySeeded.size(), newlySeeded);
        }
    }
}
