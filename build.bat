@echo off
echo Building Angular Compiler Project...

REM Compile all Java files
javac -cp "antlr4-4.13.2-complete.jar;." *.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\ASTNodeClasses\FileStructure\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\ASTNodeClasses\ComponentSpecific\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\ASTNodeClasses\DeclarationsAndStatements\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\ASTNodeClasses\Expressions\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\ASTNodeClasses\HelperStructure\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\ASTNodeClasses\Statements\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\CodeGeneration\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\ErrorHandling\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\ErrorHandling\SemanticChecks\AngularChecks\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\ErrorHandling\SemanticChecks\TypeScriptChecks\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\SymbolTableClasses\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\SymbolTableClasses\Rows\*.java
javac -cp "antlr4-4.13.2-complete.jar;." Classes\SymbolTableClasses\Tables\*.java

echo Build completed successfully!
echo Run the program with: java -cp "antlr4-4.13.2-complete.jar;." Main
pause
