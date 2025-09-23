import java.util.Arrays;
import java.util.List;

/**
 * PostgreSQL vCPU Estimation Utility
 * 
 * This class provides methods to estimate vCPU requirements for PostgreSQL
 * based on various workload characteristics and deployment scenarios.
 */
class PostgreSQLvCPUEstimator {
    
    // Base vCPU requirements for different PostgreSQL deployment types
    public static final int MIN_VCPU_SMALL = 2;
    public static final int MIN_VCPU_MEDIUM = 4;
    public static final int MIN_VCPU_LARGE = 8;
    
    // Workload type multipliers
    public enum WorkloadType {
        OLTP(1.0, "Online Transaction Processing - high concurrency, small transactions"),
        OLAP(1.5, "Online Analytical Processing - complex queries, data warehousing"),
        MIXED(1.2, "Mixed workload - combination of OLTP and OLAP"),
        READ_HEAVY(0.8, "Read-heavy workload - mostly SELECT operations"),
        WRITE_HEAVY(1.3, "Write-heavy workload - frequent INSERT/UPDATE/DELETE");
        
        private final double multiplier;
        private final String description;
        
        WorkloadType(double multiplier, String description) {
            this.multiplier = multiplier;
            this.description = description;
        }
        
        public double getMultiplier() { return multiplier; }
        public String getDescription() { return description; }
    }
    
    public static void main(String[] args) {
        System.out.println("PostgreSQL vCPU Estimation Tool");
        System.out.println("===============================");
        
        // Example calculations
        System.out.println("\nExample vCPU estimations:");
        
        // Small OLTP application
        int smallOLTP = estimateVCPU(100, 50, 10, WorkloadType.OLTP);
        System.out.println("Small OLTP (100 connections, 50GB data): " + smallOLTP + " vCPUs");
        
        // Medium OLAP workload
        int mediumOLAP = estimateVCPU(50, 500, 100, WorkloadType.OLAP);
        System.out.println("Medium OLAP (50 connections, 500GB data): " + mediumOLAP + " vCPUs");
        
        // Large mixed workload
        int largeMixed = estimateVCPU(200, 1000, 500, WorkloadType.MIXED);
        System.out.println("Large Mixed (200 connections, 1TB data): " + largeMixed + " vCPUs");
        
        System.out.println("\nWorkload Types:");
        for (WorkloadType type : WorkloadType.values()) {
            System.out.println("- " + type.name() + ": " + type.getDescription());
        }
        
        System.out.println("\nGeneral Guidelines:");
        printGeneralGuidelines();
    }
    
    /**
     * Estimates vCPU requirements based on workload characteristics
     * 
     * @param maxConnections Maximum concurrent connections expected
     * @param dataSizeGB Database size in GB
     * @param avgQPS Average queries per second
     * @param workloadType Type of workload (OLTP, OLAP, etc.)
     * @return Estimated vCPU count
     */
    public static int estimateVCPU(int maxConnections, int dataSizeGB, int avgQPS, WorkloadType workloadType) {
        // Base calculation using multiple factors
        double baseVCPU = calculateBaseVCPU(maxConnections, dataSizeGB, avgQPS);
        
        // Apply workload type multiplier
        double adjustedVCPU = baseVCPU * workloadType.getMultiplier();
        
        // Ensure minimum requirements
        int estimatedVCPU = Math.max((int) Math.ceil(adjustedVCPU), MIN_VCPU_SMALL);
        
        return estimatedVCPU;
    }
    
    /**
     * Calculates base vCPU requirements using standard formulas
     */
    private static double calculateBaseVCPU(int maxConnections, int dataSizeGB, int avgQPS) {
        // Connection-based calculation (rule of thumb: 1 vCPU per 25-50 connections)
        double connectionVCPU = maxConnections / 40.0;
        
        // Data size-based calculation (for indexing, caching, maintenance)
        double dataSizeVCPU = Math.log(dataSizeGB + 1) / Math.log(2) * 0.5;
        
        // QPS-based calculation (1 vCPU can handle ~100-200 simple queries/sec)
        double qpsVCPU = avgQPS / 150.0;
        
        // Take the maximum of these factors as the primary driver
        return Math.max(Math.max(connectionVCPU, dataSizeVCPU), qpsVCPU);
    }
    
    /**
     * Estimates vCPU for specific PostgreSQL deployment scenarios
     */
    public static int estimateForDeploymentSize(String deploymentSize) {
        switch (deploymentSize.toLowerCase()) {
            case "development":
                return 2; // 2 vCPUs for development environments
            case "staging":
                return 4; // 4 vCPUs for staging environments
            case "small-production":
                return 4; // 4-8 vCPUs for small production
            case "medium-production":
                return 8; // 8-16 vCPUs for medium production
            case "large-production":
                return 16; // 16+ vCPUs for large production
            case "enterprise":
                return 32; // 32+ vCPUs for enterprise workloads
            default:
                return MIN_VCPU_SMALL; // Default minimum
        }
    }
    
    /**
     * Provides PostgreSQL-specific performance considerations
     */
    public static void analyzePerformanceFactors(int vCPUCount, int maxConnections, int dataSizeGB) {
        System.out.println("\nPerformance Analysis for " + vCPUCount + " vCPUs:");
        
        // Connection pool sizing
        int recommendedMaxConnections = vCPUCount * 25; // Conservative estimate
        if (maxConnections > recommendedMaxConnections) {
            System.out.println("WARNING: Connection count (" + maxConnections + ") may be too high for " + vCPUCount + " vCPUs");
            System.out.println("Recommended max connections: " + recommendedMaxConnections);
        }
        
        // Work_mem calculation (PostgreSQL specific)
        int workMemMB = Math.max(4, (int)(1024 / maxConnections * 0.8)); // Conservative work_mem
        System.out.println("Recommended work_mem: " + workMemMB + "MB");
        
        // Shared_buffers recommendation
        int sharedBuffersMB = Math.min(dataSizeGB * 256, vCPUCount * 512); // 25% of RAM or data size
        System.out.println("Recommended shared_buffers: " + sharedBuffersMB + "MB");
        
        // Checkpoint and WAL settings
        if (vCPUCount >= 8) {
            System.out.println("Consider: max_wal_size=4GB, checkpoint_completion_target=0.9");
        }
    }
    
    /**
     * Prints general guidelines for PostgreSQL vCPU estimation
     */
    private static void printGeneralGuidelines() {
        List<String> guidelines = Arrays.asList(
            "1. Start with minimum 2 vCPUs for any PostgreSQL instance",
            "2. Add 1 vCPU for every 25-50 concurrent connections",
            "3. OLAP workloads need 50% more vCPUs than OLTP",
            "4. Scale vertically first, then horizontally",
            "5. Monitor CPU utilization and scale when consistently >70%",
            "6. Consider pgBouncer for connection pooling to reduce vCPU needs",
            "7. SSDs reduce I/O wait, allowing higher CPU utilization",
            "8. PostgreSQL benefits from fewer, faster cores over many slower cores",
            "9. Leave 1-2 vCPUs for OS and monitoring processes",
            "10. Test with realistic workloads before production deployment"
        );
        
        for (String guideline : guidelines) {
            System.out.println(guideline);
        }
    }
    
    /**
     * Quick estimation method for common scenarios
     */
    public static void quickEstimate() {
        System.out.println("\nQuick vCPU Estimation Guide:");
        System.out.println("Development: 2 vCPUs");
        System.out.println("Small app (<100 users): 4 vCPUs");
        System.out.println("Medium app (100-1000 users): 8 vCPUs");
        System.out.println("Large app (1000+ users): 16+ vCPUs");
        System.out.println("Data warehouse: 16-32+ vCPUs");
    }
}