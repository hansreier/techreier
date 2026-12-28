How to calculate.

The easiest way to get started is simply to press "Calculate" in the quadratic equation example.
Under the question mark button, you will find an overview of available mathematical symbols, functions, constants, and predefined variables.

- **Formulas:** E.g. `y = x^2 + sin(x) / 3`. A variable can be assigned a single result and used in subsequent formulas.
- **Functions:** E.g. `f(x;y) = log10(x) * y`. Must be defined above where they are executed.
- **Commands:** Are always at the top level of an expression. Always return a result. Can also control the flow.
- **Variables:** Use the predefined variables (`res` shows the last result), or define your own before the equals sign.
- **Separators:** Always use `;` between expressions and between function parameters.
- **Line breaks and comments:** The calculator ignores line breaks, and you can add comments to the code.
- **Loops:** Everything between `repeat;` and `until(boolean expression);` is repeated.
- **Table view:** The `print` command with a variable number of parameters displays a table below the input field.
- **Results:** All calculated variable values are displayed at the bottom.

It is recommended to use copy and paste with a plain text editor.
All input and calculations are lost once your session expires or you leave the page.
You can use the same technique to copy from the results back into the input field.
Remember that everything is either functions or simple variable assignments.
The calculator is a floating-point calculator, also for boolean expressions (`false = 0`, `true = 1`).
The table view cannot pick up whether a variable is boolean, whereas the variable view does.

However, you still have access to logical operations that return true (1) or false (0).
You can continue calculating with true and false as if they were regular numbers.
The simple assumptions are that >=0.5 is true, and <0.5 or NaN is false.
When storing values in a Boolean variable, it is normalized to 0 and 1.
The return type of the expression defines the variable type (Boolean or Double) when displayed.

You can use Norwegian `,` or English `.` as the decimal separator.
Implicit multiplication is allowed in some common use cases.

**Negative numbers cannot have a space after minus.**

**Tip:** Use `if` / `elseif` / `else` / `endif` for conditional logic:

```
if (x > 0);
  y = sin(x);
elseif (x < 0);
  y = cos(x);
else;
  y = 0;
endif;
```
For simple inline calculations, you can also use the `select` function: `select(x > 0; sin(x); cos(x));`


**Remember to end each statement with a semicolon.**

Without a semicolon, separate expressions are interpreted as one combined expression.
Trigonometric functions use radians by default, but can be set to degrees using the `radians` variable.

```
radians = false;
sin(90)
```

Without the semicolon, this is interpreted as `radians = false * sin(90)`,
which assigns 0 (false) to radians instead of calculating sin(90) in degrees.

Table view on screen (See also the braking distance template):
```
x {m} = 0;
print("x";"y";"note");
repeat;
   x = x + 1;
   y {m^2} = x^2;
   if (y > 10);
      print(x;y;"large");
   else;
      print(x;y;"small");
   endif;
until(x >= 5);
```

The example also shows some control flow commands, including `repeat;` and `until(...)`.
Remark that the first time a variable is defined, a unit can be assigned to it. 
This is not used in calculations, but only when printing the results.

### About the calculator

Parts:
- Preparse: Simple syntax checks and tokenization
- Parse: Reordering tokens using a recursive parser into an instruction list for RPN, including a statement parser 
- Calculate: Executing RPN calculations on the stack using the RPN instruction list
- Variables: You can use floating-point variables in parsing and calculation
- Board: A digital board where multiple expressions are calculated in sequence, including custom functions and simple loops.
- Results: Display of variables with calculated values from the board, and table view from print commands

The parser returns a compiled list of tokens to be used for subsequent calculations.
This provides the foundation for repeatable calculations without reparsing mathematical formulas.
With repeatable calculations, it is easy to extend with graphics; including time-based simulations based on physical laws.
Results are only stored temporarily and not in any database. 
I call this simple script language for Ask, 
named after the Norwegian forest cat architect on the chair next to me. 