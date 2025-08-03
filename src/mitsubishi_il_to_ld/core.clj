(ns mitsubishi-il-to-ld.core
  (:require [cljfx.api :as fx]
            [mitsubishi-il-to-ld.il-parser :as parser]
            [mitsubishi-il-to-ld.ld-generator :as ld-gen]
            [clojure.string :as str])
  (:gen-class))

(def *state
  (atom {:il-text ""
         :ld-output ""
         :error-message ""}))

(defn update-il-text [text]
  (swap! *state assoc :il-text text))

(defn convert-il-to-ld [_]
  (let [il-text (:il-text @*state)]
    (println "Converting IL text:" il-text)
    (try
      (let [parsed-il (parser/parse-il il-text)
            _ (println "Parsed IL:" parsed-il)
            ld-ascii (ld-gen/generate-ld-ascii parsed-il)
            _ (println "Generated LD:" ld-ascii)]
        (swap! *state assoc 
               :ld-output ld-ascii
               :error-message ""))
      (catch Exception e
        (println "Error occurred:" (.getMessage e))
        (swap! *state assoc 
               :ld-output ""
               :error-message (str "Error: " (.getMessage e)))))))

(defn root [{{:keys [il-text ld-output error-message]} :state}]
  {:fx/type :stage
   :showing true
   :title "Mitsubishi IL to LD Converter"
   :width 1000
   :height 700
   :scene {:fx/type :scene
           :root {:fx/type :v-box
                  :spacing 10
                  :padding 10
                  :children [{:fx/type :label
                             :text "Mitsubishi IL to Ladder Diagram Converter"
                             :style {:-fx-font-size 16
                                    :-fx-font-weight "bold"}}
                            
                            {:fx/type :h-box
                             :spacing 10
                             :children [{:fx/type :v-box
                                        :spacing 5
                                        :children [{:fx/type :label
                                                   :text "IL Input:"}
                                                  {:fx/type :text-area
                                                   :text il-text
                                                   :on-text-changed #(update-il-text %)
                                                   :pref-width 400
                                                   :pref-height 200
                                                   :style {:-fx-font-family "monospace"}}
                                                  {:fx/type :button
                                                   :text "Convert to LD"
                                                   :on-action convert-il-to-ld
                                                   :pref-width 150
                                                   :style {:-fx-font-size 12}}]}
                                       
                                       {:fx/type :v-box
                                        :spacing 5
                                        :children [{:fx/type :label
                                                   :text "LD Output (ASCII):"}
                                                  {:fx/type :text-area
                                                   :text ld-output
                                                   :editable false
                                                   :pref-width 500
                                                   :pref-height 400
                                                   :style {:-fx-font-family "monospace"
                                                          :-fx-font-size 10}}]}]}
                            
                            {:fx/type :label
                             :text error-message
                             :style {:-fx-text-fill "red"}
                             :visible (not (str/blank? error-message))
                             :managed (not (str/blank? error-message))}
                            
                            {:fx/type :label
                             :text "Sample IL Instructions: LD X0, AND X1, OR X2, OUT Y0"
                             :style {:-fx-font-size 10
                                    :-fx-text-fill "gray"}}]}}})

(def renderer
  (fx/create-renderer
    :middleware (fx/wrap-map-desc assoc :fx/type root)))

(defn -main [& args]
  (fx/mount-renderer *state renderer))
