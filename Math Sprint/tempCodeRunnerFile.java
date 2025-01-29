 while (true) {
        try {
            System.out.println("Select operators to include (e.g., + - * /): ");
            System.out.println("Enter operators separated by space (e.g., + - *): ");
            String[] operatorsInput = scanner.nextLine().trim().split(" ");
            for (String op : operatorsInput) {
                if (!op.matches("[+\\-*/]")) {throw new IllegalArgumentException("Invalid operator: " + op);}
                operators.add(op);
            }
            if (operators.isEmpty()) {throw new IllegalArgumentException("At least one operator must be selected.");}
            break;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }