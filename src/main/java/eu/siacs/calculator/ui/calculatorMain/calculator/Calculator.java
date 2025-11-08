package eu.siacs.calculator.ui.calculatorMain.calculator;

import android.icu.math.BigDecimal;
import android.os.Build;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

import eu.siacs.calculator.ui.calculatorMain.utils.Utils;

/**
 * @author 30415
 */
public class Calculator {
    /**
     * 四个列表
     * 储存运算符（代号）, 包括三角函数指数函数等
     * 储存运算符的优先等级
     * 专门储存特殊运算符（代号）
     * 共有 + - × ÷ ln log sin cos tan cot sin⁻¹ cos⁻¹ tan⁻¹ cot⁻¹ ^ () exp
     */
    private static final List<String> CALC_LIST = Arrays.asList("l", "g", "i", "a", "n", "v", "s", "c", "t", "e", "o", "^", "×", "÷", "+", "-", "(", ")");
    private static final List<Integer> ORDER_LIST = Arrays.asList(5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 4, 3, 3, 2, 2, 1, 1);
    private static final List<String> SPECIAL_LIST = Arrays.asList("l", "g", "i", "a", "n", "v", "s", "c", "t", "e", "o");
    private static final List<String> OB_SPECIAL = Arrays.asList("ln", "log", "sin⁻¹", "cos⁻¹", "tan⁻¹", "cot⁻¹", "sin", "cos", "tan", "exp", "cot");

    private final boolean useRad;

    public Calculator(boolean rad) {
        useRad = rad;
    }

    public BigDecimal calc(String str) {
        String res = calculate(change(str), useRad);
        if (res == null) {
            return null;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                return new BigDecimal(res);
            } catch (NumberFormatException e) {
                // Handle or log the exception if res is not a valid number
                return null;
            }
        }
        // Handle cases where Android version is below Nougat (API 24)
        return null; // or any default BigDecimal value if required
    }
    public List<String> change(String func) {
        for (int i = 0; i < OB_SPECIAL.size(); i++) {

            func = func.replace(OB_SPECIAL.get(i), SPECIAL_LIST.get(i));
        }

        List<String> numList = new ArrayList<>();

        List<String> obList = new ArrayList<>();
        func = func.replace(" ", "");

        String temp;

        int i = 0;

        while (i < func.length()) {
            temp = func.substring(i, i + 1);
            StringBuilder num = new StringBuilder();

            while (!CALC_LIST.contains(temp)) {

                num.append(temp);
                i = i + 1;
                try {
                    temp = func.substring(i, i + 1);
                } catch (Exception ex) {
                    break;
                }
            }
            if (!num.toString().isEmpty()) {
                numList.add(num.toString());
                //添加数字入栈S2
            }

            if (i == 0 && "-".equals(temp)) {
                numList.add("0");
            } else if (i != 0 && "-".equals(temp)) {
                if (func.charAt(i - 1) == '(') {
                    numList.add("0");
                }
            }
            if (CALC_LIST.contains(temp)) {
                if (obList.isEmpty()) {
                    //如果是S1空着, 直接入栈
                    obList.add(temp);
                } else {
                    if ("(".equals(temp)) {

                        obList.add(temp);
                    } else if (")".equals(temp)) {

                        String last = obList.get(obList.size() - 1);
                        while (!"(".equals(last)) {
                            numList.add(obList.get(obList.size() - 1));
                            obList.remove(obList.size() - 1);
                            last = obList.get(obList.size() - 1);
                        }
                        obList.remove(obList.size() - 1);

                        try {
                            if (SPECIAL_LIST.contains(obList.get(obList.size() - 1))) {
                                numList.add(obList.get(obList.size() - 1));
                                obList.remove(obList.size() - 1);
                            }
                        } catch (Exception ignored) {
                        }
                    } else {

                        int order1 = ORDER_LIST.get(CALC_LIST.indexOf(obList.get(obList.size() - 1)));
                        int order2 = ORDER_LIST.get(CALC_LIST.indexOf(temp));
                        if (order2 > order1) {
                            obList.add(temp);
                            //优先级高, 直接压入S1
                        } else {

                            while (order2 <= order1) {
                                numList.add(obList.get(obList.size() - 1));
                                obList.remove(obList.size() - 1);
                                if (obList.isEmpty()) {
                                    break;
                                }
                                order1 = ORDER_LIST.get(CALC_LIST.indexOf(obList.get(obList.size() - 1)));
                            }
                            obList.add(temp);
                        }
                    }
                }
                i += 1;
            }
        }
        while (!obList.isEmpty()) {
            numList.add(obList.get(obList.size() - 1));
            obList.remove(obList.size() - 1);
        }
        return numList;
    }

    /**
     * 运算符的定义
     */
    public BigDecimal division(BigDecimal i1, BigDecimal i2) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return i1.divide(i2, 15, BigDecimal.ROUND_HALF_UP);
        }
        return null;
    }

    public double cot(double i2) {
        return (1 / Math.tan(i2));
    }

    public double acot(double i2) {
        return (Math.PI / 2 - Math.atan(i2));
    }

    /**
     * 计算后缀表达式
     */
    public String calculate(List<String> list, boolean useDeg) {
        Deque<String> numStack = new LinkedList<>();

        for (String s : list) {
            if (CALC_LIST.contains(s)) {
                BigDecimal result;
                if (SPECIAL_LIST.contains(s)) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        result = BigDecimal.valueOf(calculateSpecialFunction(numStack.pop(), s, useDeg));
                    }
                    else {
                        return null;
                    }
                } else {
                    result = calculateOperator(numStack.pop(), numStack.pop(), s);
                    if (null == result) {
                        return null;
                    }
                }
                numStack.push(result.toBigDecimal().toPlainString());
            } else {
                numStack.push(s);
            }
        }

        return numStack.pop();
    }

    private double calculateSpecialFunction(String number, String function, boolean useRad) {
        double num = Double.parseDouble(number);
        double numRad = num;

        if (useRad) {
            numRad = Math.toRadians(num);
        }

        return switch (function) {
            case "s" -> Math.sin(numRad);
            case "c" -> Math.cos(numRad);
            case "t" -> Math.tan(numRad);
            case "o" -> cot(numRad);
            case "i" -> Math.asin(numRad);
            case "a" -> Math.acos(numRad);
            case "n" -> Math.atan(numRad);
            case "v" -> acot(numRad);
            case "e" -> Math.exp(num);
            case "l" -> Math.log(num);
            case "g" -> Math.log10(num);
            default -> 0;
        };
    }

    private BigDecimal calculateOperator(String number1, String number2, String operator) {
        BigDecimal num2 = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            num2 = new BigDecimal(number1);
            BigDecimal num1 = new BigDecimal(number2);



        switch (operator) {
            case "+" -> {
                return num1.add(num2);
            }
            case "-" -> {
                return num1.subtract(num2);
            }
            case "×" -> {
                return num1.multiply(num2);
            }
            case "÷" -> {
                return division(num1, num2);
            }
            case "^" -> {
                if (num2.compareTo(BigDecimal.ZERO) == 0) {
                    return BigDecimal.ONE;
                } else if (num2.compareTo(BigDecimal.ONE) == 0) {
                    return num1;
                } else if (num2.compareTo(BigDecimal.ONE) < 0) {
                    return BigDecimal.valueOf(Math.pow(num1.doubleValue(), num2.doubleValue()));
                } else {
                    if (num2.compareTo(BigDecimal.valueOf(1000)) < 0) {
                        if (new BigDecimal(Utils.removeZeros(num2.toBigDecimal().toPlainString())).scale() <= 0) {
                            return num1.pow(num2);
                        } else {
                            return BigDecimal.valueOf(Math.pow(num1.doubleValue(), num2.doubleValue()));
                        }
                    } else {
                        return null;
                    }
                }
            }
            default -> {
                return BigDecimal.ZERO;
            }
        }
        }

        return null;
    }
}
