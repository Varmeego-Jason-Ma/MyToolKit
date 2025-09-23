# MyToolKit - PostgreSQL vCPU Estimation Guide

This toolkit provides utilities for estimating vCPU requirements for PostgreSQL deployments.

## PostgreSQL vCPU Estimator

The `PostgreSQLvCPUEstimator` class helps you estimate the appropriate number of vCPUs needed for your PostgreSQL database based on workload characteristics.

### Features

- **Workload-based estimation**: Different calculations for OLTP, OLAP, Mixed, Read-heavy, and Write-heavy workloads
- **Multi-factor analysis**: Considers concurrent connections, data size, and query throughput
- **Deployment scenarios**: Quick estimates for common deployment sizes
- **Performance analysis**: PostgreSQL-specific configuration recommendations
- **Best practices**: Built-in guidelines and recommendations

### Usage

#### Basic Usage

```bash
# Compile and run the estimator
javac PostgreSQLvCPUEstimator.java
java PostgreSQLvCPUEstimator
```

#### Programmatic Usage

```java
// Estimate vCPUs for a specific workload
int vCPUs = PostgreSQLvCPUEstimator.estimateVCPU(
    maxConnections,  // Maximum concurrent connections
    dataSizeGB,      // Database size in GB
    avgQPS,          // Average queries per second
    workloadType     // OLTP, OLAP, MIXED, READ_HEAVY, or WRITE_HEAVY
);

// Quick estimate for deployment size
int devVCPUs = PostgreSQLvCPUEstimator.estimateForDeploymentSize("development");
int prodVCPUs = PostgreSQLvCPUEstimator.estimateForDeploymentSize("large-production");

// Get performance analysis and recommendations
PostgreSQLvCPUEstimator.analyzePerformanceFactors(vCPUCount, maxConnections, dataSizeGB);
```

### Workload Types

1. **OLTP** (Online Transaction Processing): High concurrency, small transactions
2. **OLAP** (Online Analytical Processing): Complex queries, data warehousing
3. **MIXED**: Combination of OLTP and OLAP workloads
4. **READ_HEAVY**: Mostly SELECT operations
5. **WRITE_HEAVY**: Frequent INSERT/UPDATE/DELETE operations

### Deployment Sizes

- **Development**: 2 vCPUs
- **Staging**: 4 vCPUs
- **Small Production**: 4 vCPUs
- **Medium Production**: 8 vCPUs
- **Large Production**: 16 vCPUs
- **Enterprise**: 32+ vCPUs

### Estimation Methodology

The estimator uses multiple factors to calculate vCPU requirements:

1. **Connection-based**: 1 vCPU per 25-50 concurrent connections
2. **Data size-based**: Logarithmic scaling for indexing and maintenance operations
3. **Throughput-based**: 1 vCPU can handle ~100-200 simple queries/second
4. **Workload multipliers**: Applied based on workload characteristics

### Best Practices

1. Start with minimum 2 vCPUs for any PostgreSQL instance
2. Scale vertically first, then horizontally
3. Monitor CPU utilization and scale when consistently >70%
4. Consider connection pooling (pgBouncer) to reduce vCPU needs
5. Use SSDs to reduce I/O wait and allow higher CPU utilization
6. PostgreSQL benefits from fewer, faster cores over many slower cores
7. Reserve 1-2 vCPUs for OS and monitoring processes
8. Always test with realistic workloads before production deployment

### Performance Recommendations

The tool also provides PostgreSQL-specific configuration recommendations:

- **work_mem**: Memory allocation per query operation
- **shared_buffers**: PostgreSQL's shared memory buffer cache
- **max_wal_size**: Write-Ahead Logging size for high-performance workloads
- **checkpoint_completion_target**: Checkpoint timing optimization

### Testing

Run the test suite to verify the estimator functionality:

```bash
javac PostgreSQLvCPUEstimatorTest.java
java PostgreSQLvCPUEstimatorTest
```

### Example Output

```
PostgreSQL vCPU Estimation Tool
===============================

Example vCPU estimations:
Small OLTP (100 connections, 50GB data): 3 vCPUs
Medium OLAP (50 connections, 500GB data): 7 vCPUs
Large Mixed (200 connections, 1TB data): 6 vCPUs

Performance Analysis for 8 vCPUs:
Recommended work_mem: 4MB
Recommended shared_buffers: 4096MB
Consider: max_wal_size=4GB, checkpoint_completion_target=0.9
```

## Other Tools

### MathOperation

A utility class with mathematical operations including:
- `specialMax()`: Finds maximum with simulated processing delay
- `smartMax()`: Efficient maximum finding in integer lists

```bash
javac MathOperation.java
java MathOperation
```

## Building and Running

This toolkit requires Java 11 or higher. All utilities are standalone and can be compiled and run independently.

```bash
# Compile all classes
javac *.java

# Run individual tools
java PostgreSQLvCPUEstimator
java MathOperation
java PostgreSQLvCPUEstimatorTest
```