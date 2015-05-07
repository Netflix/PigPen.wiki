(ns pigpen-wiki.core
  (:require [clojure.test]))

(defn get-forms [md]
  (->>
    (slurp md)
    (re-seq #"(?is)```\sclj(.*?)```")
    (mapcat (comp read-string #(str "[| " % "]") second))))

(defn split-forms [md forms]
  (let [p (atom 0)]
    (->> forms
      (partition-by #(if ('#{=> |} %) (swap! p inc) @p))
      (map-indexed vector)
      (mapcat (fn [[i [type actual expected :as forms]]]
                (case type
                  => [actual
                      `(clojure.test/deftest ~(symbol (str "test-" md "-" i))
                         (clojure.test/testing ~(str actual)
                           (clojure.test/is (= ~actual ~expected))))]
                  | (next forms)))))))

(defn get-forms* [md]
  (->> md
    get-forms
    (split-forms md)))

(defn prn-eval [form]
  (prn '=> form)
  (let [r (eval form)]
    (prn r)
    r))

(defn try-eval [form]
  (try
    (eval form)
    (catch Throwable z
      (throw (ex-info "Exception while evaluating"
                      {:form form} z)))))

(defn test-markdown [n md]
  (println "\nParsing " md)
  (binding [*ns* (create-ns n)]
    (eval `(ns ~n))
    (doall
      (->> md
        get-forms
        (split-forms md)
        (map try-eval)))
    (clojure.test/run-tests)))

