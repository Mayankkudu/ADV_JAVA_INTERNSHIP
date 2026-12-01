LIBRARY MANAGEMENT SYSTEM - Advanced Java Day 1
Requirements: JDK 11 or later. No external libraries or database.

1. Extract all six .java files into a folder.
2. Open a terminal in the folder.
3. Compile: javac *.java
4. Run: java Main

The application creates library.ser on Save and Exit and report.txt when Export Report is selected. Keep library.ser in the same working directory between runs. Use only the data file generated locally by this program; never load untrusted serialized files.

Design: book IDs represent individual copies, categories are case-sensitive, price sorting is descending, and returned books are automatically issued to the first waiting member. Data is saved on normal exit (and on EOF), not after every operation.
