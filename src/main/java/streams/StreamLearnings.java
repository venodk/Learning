package streams;

import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

public class StreamLearnings {

    public static void main(String[] args) {
        //1. Group the Employees by city.
        Map<String, List<Employee>> empByCity = empList.stream()
                .collect(Collectors.groupingBy(Employee::city));

        //2. Group the Employees by age.
        Map<Integer, List<Employee>> empByAge = empList.stream()
                .collect(Collectors.groupingBy(Employee::age));

        //3. Find the count of male and female employees present in the organization.
        Map<String, Long> noOfMaleAndFemaleEmployees = empList.stream()
                .collect(Collectors.groupingBy(Employee::gender, Collectors.counting()));

        //4. Find the names of all departments in the organization.
        List<String> allDepartments = empList.stream()
                .map(Employee::deptName)
                .distinct()
                .toList();

        //5. Find employee details whose age is greater than 28.
        List<Employee> empWithAgeGreaterThan28 = empList.stream()
                .filter(e -> e.age() > 28)
                .toList();

        //6. Find maximum age of employee.
        OptionalInt maxAge = empList.stream()
                .mapToInt(Employee::age)
                .max();

        //7. Find average age of Male and Female Employees.
        Map<String, Double> avgAgeByGender = empList.stream()
                .collect(Collectors.groupingBy(Employee::gender, Collectors.averagingInt(Employee::age)));

        //8. Find the number of employees in each department.
        Map<String, Long> countByDept = empList.stream()
                .collect(Collectors.groupingBy(Employee::deptName, Collectors.counting()));

        //9. Find the oldest employee.
        Optional<Employee> oldestEmp = empList.stream()
                .max(Comparator.comparingInt(Employee::age));

        //10. Find the youngest female employee.
        Optional<Employee> youngestFemaleEmp = empList.stream()
                .filter(e -> "F".equalsIgnoreCase(e.gender()))
                .min(Comparator.comparingInt(Employee::age));

        //11. Partition employees whose age is greater than 30 and less than or equal to 30.
        Map<Boolean, List<Employee>> partitionEmployeesByAge = empList.stream()
                .collect(Collectors.partitioningBy(e -> e.age() > 30));

        //12. Find the department name which has the highest number of employees.
        Optional<String> deptWithMaxEmployees = empList.stream()
                .collect(Collectors.groupingBy(Employee::deptName, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);

        //13. Find if there are any employees from HR Department.
        boolean hasHrEmployees = empList.stream()
                .anyMatch(e -> "HR".equalsIgnoreCase(e.deptName()));

        //14. Find the department names where the number of employees in the department is over 3.
        List<String> deptsWithOver3Employees = empList.stream()
                .collect(Collectors.groupingBy(Employee::deptName, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() > 3)
                .map(Map.Entry::getKey)
                .toList();

        //15. Find all employees who live in 'Blore' city, sort them by their name.
        List<Employee> bangaloreEmployees = empList.stream()
                .filter(e -> "Blore".equalsIgnoreCase(e.city()))
                .sorted(Comparator.comparing(Employee::name))
                .toList();

        //16. Find number of employees in the 'Blore' city.
        long bangaloreEmployeeCount = empList.stream()
                .filter(e -> "Blore".equalsIgnoreCase(e.city()))
                .count();

        //17. Sort employees by age and name fields.
        List<Employee> sortedByAgeAndName = empList.stream()
                .sorted(Comparator.comparingInt(Employee::age).thenComparing(Employee::name))
                .toList();

        //18. Find the highest experienced employee in the organization.
        Optional<Employee> seniorEmp = empList.stream()
                .min(Comparator.comparingInt(Employee::yearOfJoining));

        //19. Find average and total salary of the organization.
        LongSummaryStatistics empSalaryStats = empList.stream()
                .mapToLong(Employee::salary)
                .summaryStatistics();
        double averageSalary = empSalaryStats.getAverage();
        long totalSalary = empSalaryStats.getSum();

        //20. Find average salary of each department.
        Map<String, Double> avgSalaryByDept = empList.stream()
                .collect(Collectors.groupingBy(Employee::deptName, Collectors.averagingLong(Employee::salary)));

        //21. Find the highest salary in the organization.
        Optional<Employee> empHighestSalary = empList.stream()
                .max(Comparator.comparingLong(Employee::salary));

        //22. Find second-highest salary in the organization.
        Optional<Employee> secondHighestSalaryEmp = empList.stream()
                .sorted(Comparator.comparingLong(Employee::salary).reversed())
                .skip(1)
                .findFirst();

        //23. Find Nth highest salary in the organization.
        int n = 9; // this can be any nth number for the highest salary (1-based)
        Optional<Employee> nthHighestSalaryEmp = empList.stream()
                .sorted(Comparator.comparingLong(Employee::salary).reversed())
                .skip(n - 1)
                .findFirst();

        //24. Find highest paid employee in the organization based on gender.
        Map<String, Employee> highestPaidByGender = empList.stream()
                .collect(Collectors.toMap(
                        Employee::gender,
                        Function.identity(),
                        BinaryOperator.maxBy(Comparator.comparingLong(Employee::salary))
                ));

        //25. Find lowest paid employee in the organization based on gender(see above).
        Map<String, Optional<Employee>> lowestPaidByGender = empList.stream()
                .collect(Collectors.groupingBy(
                        Employee::gender,
                        Collectors.minBy(Comparator.comparingLong(Employee::salary))
                ));

        //26. Sort the employees by salary in the organization in ascending order.
        List<Employee> employeesSortedBySalaryAsc = empList.stream()
                .sorted(Comparator.comparingLong(Employee::salary))
                .toList();

        //27. Sort the employees by salary in the organization in descending order.
        List<Employee> employeesSortedBySalaryDesc = empList.stream()
                .sorted(Comparator.comparingLong(Employee::salary).reversed())
                .toList();

        //28. Find highest paid employee in each department.
        Map<String, Employee> highestPaidByDept = empList.stream()
                .collect(Collectors.toMap(
                        Employee::deptName,
                        Function.identity(),
                        BinaryOperator.maxBy(Comparator.comparingLong(Employee::salary))
                ));

        //29. Find employee with second-highest salary in each department.
        Map<String, Optional<Employee>> secondHighestPaidByDept = empList.stream()
                .collect(Collectors.groupingBy(
                        Employee::deptName,
                        Collectors.collectingAndThen(Collectors.toCollection(ArrayList::new), list -> {
                            list.sort(Comparator.comparingLong(Employee::salary).reversed());
                            return list.size() > 1 ? Optional.of(list.get(1)) : Optional.empty();
                        })
                ));

        //30. Sort the employees by salary in each department in ascending order.
        Map<String, List<Employee>> sortedEmployeesByDeptAsc = empList.stream()
                .sorted(Comparator.comparingLong(Employee::salary))
                .collect(Collectors.groupingBy(Employee::deptName));

        //31. Sort the employees by salary in each department in descending order.
        Map<String, List<Employee>> sortedEmployeesByDeptDesc = empList.stream()
                .sorted(Comparator.comparingLong(Employee::salary).reversed())
                .collect(Collectors.groupingBy(Employee::deptName));

        //32 employee by department using parallel stream
        // Only worthwhile for massive datasets + CPU-heavy operations
        ConcurrentMap<String, List<Employee>> employeesByDept = empList.parallelStream()
                .collect(Collectors.groupingByConcurrent(Employee::deptName));

        //33 sorted employees by department
        //sort the entire stream first and then group them. Because Collectors.groupingBy() preserves encounter order when collecting into a List
        Map<String, List<Employee>> sortedEmployeesByDept = empList.stream()
                .sorted(Comparator.comparing(Employee::name))
                .collect(Collectors.groupingBy(Employee::deptName));

        //33 alternative
        Map<String, List<Employee>> sortedEmployeesByDept2 = empList.stream()
                .collect(Collectors.groupingBy(
                        Employee::deptName,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                list -> {
                                    list.sort(Comparator.comparing(Employee::name));
                                    return list;
                                }
                        )
                ));


    }

    private static final List<Employee> empList;

    static {
        empList = new ArrayList<>();
        empList.add(new Employee(1, "abc", 28, 123, "F", "HR", "Blore", 2020));
        empList.add(new Employee(2, "xyz", 29, 120, "F", "HR", "Hyderabad", 2015));
        empList.add(new Employee(3, "efg", 30, 115, "M", "HR", "Chennai", 2014));
        empList.add(new Employee(4, "def", 32, 125, "F", "HR", "Chennai", 2013));
        empList.add(new Employee(5, "ijk", 22, 150, "F", "IT", "Noida", 2013));
        empList.add(new Employee(6, "mno", 27, 140, "M", "IT", "Gurugram", 2017));
        empList.add(new Employee(7, "uvw", 26, 130, "F", "IT", "Pune", 2016));
        empList.add(new Employee(8, "pqr", 23, 145, "M", "IT", "Trivandam", 2015));
        empList.add(new Employee(9, "stv", 25, 160, "M", "IT", "Blore", 2010));
    }
}

record Employee(
        int id,
        String name,
        int age,
        long salary,
        String gender,
        String deptName,
        String city,
        int yearOfJoining
) {}
