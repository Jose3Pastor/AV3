(defproject calculadora-frontend "0.1.0-SNAPSHOT"
  :description "Calculadora de Calorias - Frontend"
  :dependencies [[org.clojure/clojure "1.12.2"]
                 [clj-http "3.12.3"]
                 [cheshire "5.11.0"]]
  :main ^:skip-aot calculadora-frontend.core
  :target-path "target/%s"
  :profiles {:uberjar {:aot :all
                       :jvm-opts ["-Dclojure.compiler.direct-linking=true"]}})