(ns mitsubishi-il-to-ld.ld-generator
  (:require [clojure.string :as str]))

(defn contact-symbol [contact-type operand]
  "Generate ASCII symbol for a contact"
  (case contact-type
    ("LD" "AND" "OR") (str "-]" operand "[-")
    ("LDI" "ANDI" "ORI") (str "-]/" operand "[-")
    (str "-[" operand "]-")))

(defn coil-symbol [operand]
  "Generate ASCII symbol for an output coil"
  (str "-(" operand ")-"))

(defn set-reset-symbol [instruction operand]
  "Generate ASCII symbol for SET/RST instructions"
  (case instruction
    "SET" (str "-(S:" operand ")-")
    "RST" (str "-(R:" operand ")-")
    (str "-(" operand ")-")))

(defn generate-simple-rung [instructions]
  "Generate ASCII for a simple rung (no branches)"
  (let [parts (atom [])
        rail-left "|-"
        rail-right "-|"]

    (swap! parts conj rail-left)

    (doseq [{:keys [instruction operand]} instructions]
      (case instruction
        ("LD" "LDI" "AND" "ANDI" "OR" "ORI")
        (swap! parts conj (contact-symbol instruction operand))

        "OUT"
        (swap! parts conj (coil-symbol operand))

        ("SET" "RST")
        (swap! parts conj (set-reset-symbol instruction operand))

        ;; For now, ignore branch instructions in simple mode
        nil))

    (swap! parts conj rail-right)
    (str/join "" @parts)))
(defn analyze-rung-structure [instructions]
  "Analyze rung for branches and parallel paths"
  (let [structure {:has-branches false
                   :branch-points []
                   :parallel-paths []}]
    ;; For now, return simple structure
    ;; In a full implementation, this would analyze MPS, MRD, MPP instructions
    structure))

(defn generate-rung-ascii [rung-instructions]
  "Generate ASCII representation of a single rung"
  (let [structure (analyze-rung-structure rung-instructions)]
    (if (:has-branches structure)
      ;; Complex rung with branches (simplified for demo)
      (let [lines (atom [])]
        (swap! lines conj "|- Complex rung with branches -|")
        (doseq [inst rung-instructions]
          (swap! lines conj (str "|  " (:instruction inst) " " (:operand inst))))
        (swap! lines conj "|-                             -|")
        (str/join "\n" @lines))

      ;; Simple rung
      (generate-simple-rung rung-instructions))))

(defn add-rung-spacing [rung-ascii rung-number]
  "Add proper spacing and rung number"
  (let [lines (str/split-lines rung-ascii)]
    (str "Rung " rung-number ":\n"
         (str/join "\n" lines)
         "\n")))

(defn generate-ld-ascii [{:keys [rungs]}]
  "Generate complete ASCII ladder diagram"
  (if (empty? rungs)
    "No valid rungs found."
    (let [header "=== LADDER DIAGRAM (ASCII) ===\n"
          ladder-parts (atom [header])]

      (doseq [[idx rung] (map-indexed vector rungs)]
        (let [rung-ascii (generate-rung-ascii rung)
              numbered-rung (add-rung-spacing rung-ascii (inc idx))]
          (swap! ladder-parts conj numbered-rung)))

      (swap! ladder-parts conj "=== END OF LADDER ===")
      (str/join "\n" @ladder-parts))))
;; Helper functions for more complex ladder generation
(defn create-horizontal-line [length char]
  "Create a horizontal line of specified length"
  (apply str (repeat length char)))

(defn create-vertical-connection []
  "Create vertical connection symbol"
  "|")

(defn pad-to-width [text width]
  "Pad text to specified width"
  (let [padding (- width (count text))]
    (if (pos? padding)
      (str text (apply str (repeat padding " ")))
      text)))

;; Sample output for testing
(comment
  ;; Example output:
  ;; === LADDER DIAGRAM (ASCII) ===
  ;; 
  ;; Rung 1:
  ;; |-]-[X0]-[]-[X1]-[]-[X2]-[]-( Y0 )-|
  ;; 
  ;; === END OF LADDER ===
  )
