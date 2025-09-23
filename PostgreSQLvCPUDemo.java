/**
 * Demo scenarios for PostgreSQL vCPU Estimator
 */
class PostgreSQLvCPUDemo {
    
    public static void main(String[] args) {
        System.out.println("PostgreSQL vCPU Estimation - Demo Scenarios");
        System.out.println("============================================\n");
        
        // Scenario 1: E-commerce website
        System.out.println("Scenario 1: E-commerce Website (Peak Season)");
        int ecommerceVCPU = PostgreSQLvCPUEstimator.estimateVCPU(
            300,    // 300 concurrent connections during peak
            200,    // 200GB product catalog and order data
            150,    // 150 queries per second
            PostgreSQLvCPUEstimator.WorkloadType.OLTP
        );
        System.out.println("Estimated vCPUs: " + ecommerceVCPU);
        PostgreSQLvCPUEstimator.analyzePerformanceFactors(ecommerceVCPU, 300, 200);
        
        System.out.println("\n" + "=".repeat(50) + "\n");
        
        // Scenario 2: Data Analytics Platform
        System.out.println("Scenario 2: Data Analytics Platform");
        int analyticsVCPU = PostgreSQLvCPUEstimator.estimateVCPU(
            25,     // 25 analyst connections
            2000,   // 2TB historical data
            10,     // 10 complex queries per second
            PostgreSQLvCPUEstimator.WorkloadType.OLAP
        );
        System.out.println("Estimated vCPUs: " + analyticsVCPU);
        PostgreSQLvCPUEstimator.analyzePerformanceFactors(analyticsVCPU, 25, 2000);
        
        System.out.println("\n" + "=".repeat(50) + "\n");
        
        // Scenario 3: IoT Data Collection
        System.out.println("Scenario 3: IoT Data Collection System");
        int iotVCPU = PostgreSQLvCPUEstimator.estimateVCPU(
            100,    // 100 device connections
            1000,   // 1TB sensor data
            500,    // 500 inserts per second
            PostgreSQLvCPUEstimator.WorkloadType.WRITE_HEAVY
        );
        System.out.println("Estimated vCPUs: " + iotVCPU);
        PostgreSQLvCPUEstimator.analyzePerformanceFactors(iotVCPU, 100, 1000);
        
        System.out.println("\n" + "=".repeat(50) + "\n");
        
        // Quick comparison of deployment sizes
        System.out.println("Deployment Size Comparison:");
        String[] sizes = {"development", "staging", "small-production", "medium-production", "large-production", "enterprise"};
        for (String size : sizes) {
            int vcpu = PostgreSQLvCPUEstimator.estimateForDeploymentSize(size);
            System.out.println(String.format("%-20s: %2d vCPUs", size, vcpu));
        }
        
        System.out.println("\n" + "=".repeat(50) + "\n");
        
        // Workload type comparison for same parameters
        System.out.println("Workload Type Impact (100 connections, 500GB, 100 QPS):");
        for (PostgreSQLvCPUEstimator.WorkloadType type : PostgreSQLvCPUEstimator.WorkloadType.values()) {
            int vcpu = PostgreSQLvCPUEstimator.estimateVCPU(100, 500, 100, type);
            System.out.println(String.format("%-12s: %2d vCPUs - %s", 
                type.name(), vcpu, type.getDescription()));
        }
        
        System.out.println("\n" + "=".repeat(50) + "\n");
        PostgreSQLvCPUEstimator.quickEstimate();
    }
}