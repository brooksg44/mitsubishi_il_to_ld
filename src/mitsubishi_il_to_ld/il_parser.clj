(ns mitsubishi-il-to-ld.il-parser
  (:require [clojure.string :as str]))

(defn parse-instruction [line]
  "Parse a single IL instruction line"
  (let [line (str/trim line)]
    (when-not (str/blank? line)
      (let [parts (str/split line #"\s+")
            instruction (str/upper-case (first parts))
            operand (when (> (count parts) 1) (second parts))]
        {:instruction instruction
         :operand operand
         :original line}))))

(defn validate-instruction [{:keys [instruction operand]}]
  "Validate IL instruction format"
  (case instruction
    ("LD" "LDI" "AND" "ANDI" "OR" "ORI") 
    (when-not operand
      (throw (ex-info (str "Missing operand for " instruction) {})))
    
    ("OUT" "SET" "RST")
    (when-not operand
      (throw (ex-info (str "Missing operand for " instruction) {})))
    
    ("ANB" "ORB" "MPS" "MRD" "MPP")
    ;; These don't require operands
    nil
    
    ;; Default case - unknown instruction
    (throw (ex-info (str "Unknown instruction: " instruction) {}))))
(defn parse-il [il-text]
  "Parse complete IL program into structured format"
  (let [lines (str/split-lines il-text)
        instructions (->> lines
                         (map parse-instruction)
                         (filter some?))]
    
    ;; Validate all instructions
    (doseq [inst instructions]
      (validate-instruction inst))
    
    ;; Group instructions into rungs (networks)
    ;; For simplicity, each OUT instruction ends a rung
    (let [rungs (atom [])
          current-rung (atom [])]
      
      (doseq [inst instructions]
        (swap! current-rung conj inst)
        (when (contains? #{"OUT" "SET" "RST"} (:instruction inst))
          (swap! rungs conj @current-rung)
          (reset! current-rung [])))
      
      ;; Add any remaining instructions as a rung
      (when (seq @current-rung)
        (swap! rungs conj @current-rung))
      
      {:rungs @rungs})))

;; Sample IL programs for testing
(def sample-il-programs
  {:simple "LD X0\nAND X1\nOR X2\nOUT Y0"
   :with-branches "LD X0\nAND X1\nMPS\nOR X2\nMRD\nAND X3\nMPP\nOUT Y0"
   :multiple-rungs "LD X0\nOUT Y0\n\nLD X1\nAND X2\nOUT Y1"})
