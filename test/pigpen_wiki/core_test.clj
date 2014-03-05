(ns pigpen-wiki.core-test
  (:require [clojure.test :refer :all]
            [pigpen-wiki.core :refer :all]))

(test-markdown 'pigpen-wiki "Home.md")
(test-markdown 'pigpen-wiki-tutorial "Tutorial.md")
(test-markdown 'pigpen-wiki4clj "Getting_Started_for_Clojure_Users.md")
(test-markdown 'pigpen-wiki4pig "Getting_Started_for_Pig_Users.md")
(test-markdown 'pigpen-wiki-join "Joins_and_Cogroup.md")
(test-markdown 'pigpen-wiki-fold "Folding_Data.md")
(test-markdown 'pigpen-wiki-loader "Custom_Loaders.md")
(test-markdown 'pigpen-wiki-design "Design_and_Features.md")
(test-markdown 'pigpen-wiki-subquery "Subqueries.md")
(test-markdown 'pigpen-wiki-closures "Closures.md")
