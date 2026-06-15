(defproject calculadora-backend "0.1.0-SNAPSHOT"
  :description "Calculadora de Calorias - Backend"
  :dependencies [[org.clojure/clojure "1.11.1"]
                 [compojure "1.7.0"]
                 [ring/ring-json "0.5.1"]
                 [cheshire "5.11.0"]
                 [clj-http "3.12.3"]]
  :plugins [[lein-ring "0.12.5"]]
  :ring {:handler calculadora-backend.handler/app}
  :profiles
  {:dev {:dependencies [[javax.servlet/servlet-api "2.5"]
                        [ring/ring-mock "0.4.0"]]}})