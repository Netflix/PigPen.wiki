(ns pigpen-wiki.core-test
  (:require [clojure.test :refer :all]
            [pigpen-wiki.core :refer :all]))

(test-markdown 'pigpen-wiki "Home.md")
(test-markdown 'pigpen-wiki-tutorial "Tutorial.md")
(test-markdown 'pigpen-wiki4clj "Getting Started for Clojure Users.md")
(test-markdown 'pigpen-wiki4pig "Getting Started for Pig Users.md")
(test-markdown 'pigpen-wiki4cascading "Getting Started for Cascading Users.md")
(test-markdown 'pigpen-wiki-join "Joins and Cogroup.md")
(test-markdown 'pigpen-wiki-fold "Folding Data.md")
(test-markdown 'pigpen-wiki-loader "Custom Loaders.md")
(test-markdown 'pigpen-wiki-design "Design and Features.md")
(test-markdown 'pigpen-wiki-subquery "Subqueries.md")
(test-markdown 'pigpen-wiki-closures "Closures.md")
