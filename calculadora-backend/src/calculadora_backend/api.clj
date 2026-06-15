(ns calculadora-backend.api
  (:require [clj-http.client :as http]
            [calculadora-backend.config :as config]))

(defn buscar-calorias-alimento [alimento]
  (try
    (let [resposta  (http/get "https://api.nal.usda.gov/fdc/v1/foods/search"
                              {:query-params {"query"    alimento
                                             "api_key"  config/usda-key
                                             "pageSize" 1}
                               :as :json})
          alimento  (first (get-in resposta [:body :foods]))
          nutriente (first (filter #(and (= (:nutrientName %) "Energy")
                                         (= (:unitName %) "KCAL"))
                                   (:foodNutrients alimento)))]
      (when nutriente
        (int (:value nutriente))))
    (catch Exception _
      nil)))

(defn buscar-calorias-atividade [atividade]
  (try
    (let [resposta (http/get "https://api.api-ninjas.com/v1/caloriesburned"
                             {:query-params {"activity" atividade}
                              :headers      {"X-Api-Key" config/ninjas-key}
                              :as           :json})]
      (when-let [primeiro (first (:body resposta))]
        (int (:total_calories primeiro))))
    (catch Exception _
      nil)))