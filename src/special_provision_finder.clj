(ns special-provision-finder
  (:require [tablecloth.api :as tc]
            [witan.gias :as gias]))

(def gias (-> (gias/edubaseall->ds)
              (tc/map-columns :resourced-provision?
                              [:type-of-resourced-provision-name]
                              #({"Not applicable"                   false
                                 "Resourced provision"              true
                                 "Resourced provision and SEN unit" true
                                 "SEN unit"                         false} % %))
              (tc/map-columns :sen-unit?
                              [:type-of-resourced-provision-name]
                              #({"Not applicable"                   false
                                 "Resourced provision"              false
                                 "Resourced provision and SEN unit" true
                                 "SEN unit"                         true} % %))
              (tc/map-columns :sen-provision-types-vec (map (comp keyword (partial format "sen-provision-type-%,d")) (range 1 14)) #(filterv some? %&))))

(def phases
  (into (sorted-set) (:phase-of-education-name (gias/edubaseall->ds))))

(def special-provision
  (into (sorted-set) ["Academy special converter"
                      "Academy special sponsor led"
                      "Community special school"
                      "Foundation special school"
                      "Free schools special"
                      "Non-maintained special school"
                      "Other independent special school"
                      "Special post 16 institution"]))

(def special-schools
  (into (sorted-set) ["Academy special converter"
                      "Academy special sponsor led"
                      "Community special school"
                      "Foundation special school"
                      "Free schools special"
                      "Non-maintained special school"
                      "Other independent special school"]))

(defn find-provision
  [& {:keys [phase
             special-schools
             sen-units
             resource-provision
             srps
             maintained-special-schools
             independent-special-schools
             local-authority
             provision-type]
      :or {phase                       phases
           special-schools             nil
           sen-units                   nil
           resource-provision          nil
           srps                        nil
           maintained-special-schools  nil
           independent-special-schools nil
           local-authority             nil
           provision-type              nil}}]
  (let [phase (into (sorted-set) phase)
        establishment-type (into (sorted-set) (cond
                                                (or (every? true? [special-schools
                                                                   sen-units
                                                                   resource-provision
                                                                   srps
                                                                   maintained-special-schools
                                                                   independent-special-schools])
                                                    (every? nil? [special-schools
                                                                  sen-units
                                                                  resource-provision
                                                                  srps
                                                                  maintained-special-schools
                                                                  independent-special-schools]))
                                                special-provision
                                                (true? special-schools)
                                                special-schools))
        special-schools             nil
        sen-units                   nil
        resource-provision          nil
        srps                        nil
        maintained-special-schools  nil
        independent-special-schools nil
        local-authority             nil
        provision-type              nil]
    (-> gias
        (tc/select-rows #(special-provision (:type-of-establishment-name %)))
        (tc/select-rows #(and (phase (:phase-of-education-name %))
                              (establishment-type (:type-of-establishment-name %)))))))

(comment

  (-> gias
      (tc/select-rows #(and (#{"Primary"} (:phase-of-education-name %))
                            (or (true? (:sen-unit? %))
                                (true? (:resourced-provision? %)))
                            (#{"850" "936"} (:la-code %))))
      (tc/select-columns [:urn :establishment-name :la-name :sen-provision-types-vec :postcode])
      (tc/write-csv! "/home/seb/Downloads/hants-surrey-srps.csv"))

  )
