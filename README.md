# Mitsubishi IL to LD Converter

A Clojure application that converts Mitsubishi PLC Instruction List (IL) programs to Ladder Diagram (LD) format displayed as ASCII art.

## Features

- Parse Mitsubishi IL instruction format
- Convert to ASCII-based Ladder Diagram representation
- Real-time conversion as you type
- JavaFX-based GUI using cljfx
- Support for basic IL instructions: LD, LDI, AND, ANDI, OR, ORI, OUT, SET, RST
- Support for branch instructions: MPS, MRD, MPP, ANB, ORB (basic implementation)

## Supported IL Instructions

### Basic Instructions
- `LD X0` - Load normally open contact
- `LDI X0` - Load normally closed contact  
- `AND X1` - AND with normally open contact
- `ANDI X1` - AND with normally closed contact
- `OR X2` - OR with normally open contact
- `ORI X2` - OR with normally closed contact
- `OUT Y0` - Output to coil
- `SET Y0` - Set output
- `RST Y0` - Reset output

### Branch Instructions (Basic Support)
- `MPS` - Memory push (store current result)
- `MRD` - Memory read (recall result)  
- `MPP` - Memory pop (recall and remove result)
- `ANB` - AND block
- `ORB` - OR block

## Installation & Usage

### Prerequisites
- Java 11 or higher
- Leiningen

### Running the Application

1. Clone or download the project
2. Navigate to the project directory
3. Run with Leiningen:
   ```bash
   lein run
   ```
### Building Standalone JAR

```bash
lein uberjar
java -jar target/uberjar/mitsubishi-il-to-ld-0.1.0-SNAPSHOT-standalone.jar
```

## Example Usage

### Input IL:
```
LD X0
AND X1
OR X2
OUT Y0
```

### Output LD (ASCII):
```
=== LADDER DIAGRAM (ASCII) ===

Rung 1:
|-]-[X0]-[]-[X1]-[]-[X2]-[]-( Y0 )-|

=== END OF LADDER ===
```

### Complex Example with Branches:
```
LD X0
AND X1
MPS
OR X2
MRD
AND X3
MPP
OUT Y0
```

## Project Structure

```
mitsubishi-il-to-ld/
├── project.clj              # Leiningen project configuration
├── README.md                # This file
└── src/
    └── mitsubishi_il_to_ld/
        ├── core.clj         # Main application and GUI
        ├── il_parser.clj    # IL instruction parser
        └── ld_generator.clj # ASCII ladder diagram generator
```
## Development

### Key Namespaces

- `mitsubishi-il-to-ld.core` - Main application, GUI setup with cljfx
- `mitsubishi-il-to-ld.il-parser` - Parses IL instructions into structured data
- `mitsubishi-il-to-ld.ld-generator` - Converts parsed data to ASCII ladder diagrams

### Adding New Instructions

1. Add instruction parsing logic in `il-parser.clj`
2. Add ASCII generation logic in `ld-generator.clj`
3. Update validation in `validate-instruction` function

## Limitations

This is a basic implementation focused on common IL instructions. Advanced features not yet implemented:

- Complex branch logic visualization
- Timer and counter instructions (TMR, CNT)
- Mathematical operations (ADD, SUB, MUL, DIV)
- Comparison instructions (CMP, EQ, NE, etc.)
- Advanced data movement instructions
- Function blocks

## License

EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0

## Contributing

Contributions welcome! Please focus on:
- Adding support for more IL instructions
- Improving ASCII ladder diagram layout
- Enhanced branch logic visualization
- Better error handling and validation
