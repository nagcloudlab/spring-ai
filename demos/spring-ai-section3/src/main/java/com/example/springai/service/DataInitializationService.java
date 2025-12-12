package com.example.springai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Initialize sample data on application startup
 */
@Service
@Slf4j
public class DataInitializationService {
    
    private final DocumentIndexingService indexingService;
    
    public DataInitializationService(DocumentIndexingService indexingService) {
        this.indexingService = indexingService;
    }
    
    @EventListener(ApplicationReadyEvent.class)
    public void initializeSampleData() {
        log.info("Initializing sample data...");
        
        try {
            // Sample Company Policy Documents
            indexCompanyPolicies();
            
            // Sample FAQ Documents
            indexFaqDocuments();
            
            // Sample Product Information
            indexProductInformation();
            
            log.info("Sample data initialization complete!");
            
        } catch (Exception e) {
            log.error("Failed to initialize sample data", e);
        }
    }
    
    private void indexCompanyPolicies() {
        log.info("Indexing company policies...");
        
        String vacationPolicy = """
            VACATION POLICY
            
            Full-time employees are entitled to vacation days based on their years of service:
            
            - 0-2 years: 15 days per year
            - 3-5 years: 20 days per year
            - 6+ years: 25 days per year
            
            Vacation days must be requested at least 2 weeks in advance through the HR portal.
            Unused vacation days can be carried over to the next year, up to a maximum of 5 days.
            
            Vacation requests during peak season (June-August and December) require approval from both 
            your direct manager and the department head.
            """;
        
        String remoteWorkPolicy = """
            REMOTE WORK POLICY
            
            All employees are eligible for hybrid work arrangements:
            
            - Minimum 2 days per week in office (Tuesday and Thursday are mandatory office days)
            - Up to 3 days per week remote work
            - Full remote work available with manager approval for special circumstances
            
            Remote work requirements:
            - Reliable high-speed internet connection (minimum 50 Mbps)
            - Dedicated workspace
            - Availability during core hours (10 AM - 3 PM local time)
            - Attendance at all scheduled meetings
            
            Equipment provided: Laptop, monitor, keyboard, mouse, and headset.
            """;
        
        String healthInsurancePolicy = """
            HEALTH INSURANCE POLICY
            
            The company provides comprehensive health insurance coverage:
            
            Coverage tiers:
            - Individual: 100% employer-paid
            - Employee + Spouse: 75% employer-paid
            - Employee + Children: 75% employer-paid
            - Family: 60% employer-paid
            
            Coverage includes:
            - Medical (PPO and HMO options)
            - Dental (preventive care covered 100%)
            - Vision ($200 annual allowance for glasses/contacts)
            - Prescription drugs (generic $10 copay, brand $30 copay)
            
            Coverage begins on the first day of the month following your start date.
            Open enrollment period: November 1-30 annually.
            """;
        
        indexingService.indexTextContent(
            vacationPolicy, 
            "vacation-policy.txt", 
            Map.of("category", "HR", "type", "policy", "department", "Human Resources")
        );
        
        indexingService.indexTextContent(
            remoteWorkPolicy, 
            "remote-work-policy.txt", 
            Map.of("category", "HR", "type", "policy", "department", "Human Resources")
        );
        
        indexingService.indexTextContent(
            healthInsurancePolicy, 
            "health-insurance-policy.txt", 
            Map.of("category", "HR", "type", "policy", "department", "Human Resources")
        );
        
        log.info("Company policies indexed successfully");
    }
    
    private void indexFaqDocuments() {
        log.info("Indexing FAQ documents...");
        
        List<DocumentIndexingService.FaqEntry> techFaqs = List.of(
            new DocumentIndexingService.FaqEntry(
                "How do I reset my password?",
                "To reset your password, go to the login page and click 'Forgot Password'. " +
                "Enter your email address and you'll receive a reset link within 5 minutes. " +
                "If you don't receive it, check your spam folder or contact IT support.",
                "Technical Support"
            ),
            new DocumentIndexingService.FaqEntry(
                "How do I access the VPN?",
                "Download the VPN client from the IT portal at it.company.com/vpn. " +
                "Use your company credentials to log in. For help, contact IT support at ext. 5555.",
                "Technical Support"
            ),
            new DocumentIndexingService.FaqEntry(
                "What software licenses are available?",
                "All employees have access to Microsoft Office 365, Slack, and Zoom. " +
                "Additional software (Adobe Creative Suite, development tools, etc.) can be requested " +
                "through the IT portal with manager approval.",
                "Technical Support"
            ),
            new DocumentIndexingService.FaqEntry(
                "How do I submit an expense report?",
                "Log into the expense system at expenses.company.com. Upload receipts and categorize expenses. " +
                "Reports must be submitted within 30 days of the expense date. " +
                "Reimbursements are processed within 7 business days.",
                "Finance"
            ),
            new DocumentIndexingService.FaqEntry(
                "What is the dress code?",
                "We have a business casual dress code. Jeans are acceptable Monday-Thursday. " +
                "Business professional attire is required for client meetings and Fridays when we host visitors.",
                "General"
            )
        );
        
        indexingService.indexFaqDocuments(techFaqs, Map.of("type", "faq", "department", "IT & General"));
        
        log.info("FAQ documents indexed successfully");
    }
    
    private void indexProductInformation() {
        log.info("Indexing product information...");
        
        String productCatalog = """
            PRODUCT CATALOG - Q1 2025
            
            ENTERPRISE PLAN
            Price: $299/month per user
            Features:
            - Unlimited storage
            - Advanced analytics and reporting
            - 24/7 priority support
            - Custom integrations via API
            - SSO and advanced security
            - Dedicated account manager
            - 99.99% uptime SLA
            
            PROFESSIONAL PLAN
            Price: $99/month per user
            Features:
            - 1TB storage per user
            - Standard analytics
            - Email support (24-hour response)
            - API access
            - SSO integration
            - 99.9% uptime SLA
            
            STARTER PLAN
            Price: $29/month per user
            Features:
            - 100GB storage per user
            - Basic analytics
            - Community support
            - Limited API access
            - 99.5% uptime SLA
            
            All plans include:
            - Free 30-day trial
            - No setup fees
            - Monthly or annual billing
            - Cancel anytime
            """;
        
        indexingService.indexTextContent(
            productCatalog, 
            "product-catalog.txt", 
            Map.of("category", "Product", "type", "documentation", "department", "Sales")
        );
        
        log.info("Product information indexed successfully");
    }
}
