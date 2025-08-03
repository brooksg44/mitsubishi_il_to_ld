(defproject mitsubishi-il-to-ld "0.1.0-SNAPSHOT"
  :description "Convert Mitsubishi IL (Instruction List) to LD (Ladder Diagram) ASCII format"
  :url "http://example.com/FIXME"
  :license {:name "EPL-2.0 OR GPL-2.0-or-later WITH Classpath-exception-2.0"
            :url "https://www.eclipse.org/legal/epl-2.0/"}
  :dependencies [[org.clojure/clojure "1.12.1"]
                 [cljfx "1.7.24"]
                 [org.openjfx/javafx-controls "19"]
                 [org.openjfx/javafx-fxml "19"]]
  :main ^:skip-aot mitsubishi-il-to-ld.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})
