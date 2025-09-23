/**
 * Simple test class for PostgreSQL vCPU Estimator
 */
class PostgreSQLvCPUEstimatorTest {
    
    public static void main(String[] args) {
        System.out.println("Testing PostgreSQL vCPU Estimator...");
        
        boolean allTestsPassed = true;
        
        // Test 1: Basic OLTP estimation
        int result1 = PostgreSQLvCPUEstimator.estimateVCPU(100, 50, 10, PostgreSQLvCPUEstimator.WorkloadType.OLTP);
        if (result1 < 2) {
            System.out.println("FAIL: Test 1 - OLTP estimation should be at least 2 vCPUs");
            allTestsPassed = false;
        } else {
            System.out.println("PASS: Test 1 - OLTP estimation: " + result1 + " vCPUs");
        }
        
        // Test 2: OLAP should require more vCPUs than OLTP for same parameters
        int oltpResult = PostgreSQLvCPUEstimator.estimateVCPU(50, 100, 20, PostgreSQLvCPUEstimator.WorkloadType.OLTP);
        int olapResult = PostgreSQLvCPUEstimator.estimateVCPU(50, 100, 20, PostgreSQLvCPUEstimator.WorkloadType.OLAP);
        if (olapResult <= oltpResult) {
            System.out.println("FAIL: Test 2 - OLAP should require more vCPUs than OLTP");
            allTestsPassed = false;
        } else {
            System.out.println("PASS: Test 2 - OLAP (" + olapResult + ") > OLTP (" + oltpResult + ")");
        }
        
        // Test 3: Deployment size estimation
        int devVCPU = PostgreSQLvCPUEstimator.estimateForDeploymentSize("development");
        int prodVCPU = PostgreSQLvCPUEstimator.estimateForDeploymentSize("large-production");
        if (devVCPU >= prodVCPU) {
            System.out.println("FAIL: Test 3 - Production should require more vCPUs than development");
            allTestsPassed = false;
        } else {
            System.out.println("PASS: Test 3 - Dev (" + devVCPU + ") < Production (" + prodVCPU + ")");
        }
        
        // Test 4: Performance analysis (should not crash)
        try {
            PostgreSQLvCPUEstimator.analyzePerformanceFactors(8, 200, 500);
            System.out.println("PASS: Test 4 - Performance analysis completed without errors");
        } catch (Exception e) {
            System.out.println("FAIL: Test 4 - Performance analysis threw exception: " + e.getMessage());
            allTestsPassed = false;
        }
        
        // Test 5: Quick estimate (should not crash)
        try {
            PostgreSQLvCPUEstimator.quickEstimate();
            System.out.println("PASS: Test 5 - Quick estimate completed without errors");
        } catch (Exception e) {
            System.out.println("FAIL: Test 5 - Quick estimate threw exception: " + e.getMessage());
            allTestsPassed = false;
        }
        
        System.out.println("\n" + (allTestsPassed ? "ALL TESTS PASSED!" : "SOME TESTS FAILED!"));
    }
}