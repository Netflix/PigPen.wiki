If you have an existing Pig loader you want to use, here's how to use it with PigPen.

Basically, we wrap the custom storage as a new pigpen command. The excessive comments below make the example look bloated, but it's actually very little code.

``` clj
(ns pigpen.custom-loader
  (:use clojure.test)
  (:require [pigpen.raw :as raw]
            [pigpen.core :as pig]
            [pigpen.extensions.test :refer [pigsym-zero pigsym-inc]]))

(defn load-foo
  ([location] (load-foo location {}))
  ([location opts] ;; you can add any other params here, like the args or field list
    (let [storage (raw/storage$  ;; this creates a new storage definition
                    ["my_complex_storage.jar"]   ;; the jar to reference
                    "MyComplexStorage"           ;; your loader class
                    ["name" "address" "phone"])] ;; args to pass to the loader
      (->
        (raw/load$              ;; this is a raw pig load command
          location              ;; the location of the data - this should be a string
          '[name address phone] ;; these are the fields this loader returns
          storage               ;; this is the storage we created earlier
          opts)                 ;; just pass the opts through
        (raw/bind$ ;; all of the pigpen commands work with a single binary field
                   ;; called 'value. this changes your three fields into a single
                   ;; serialized value that works with the rest of pigpen
          '(pigpen.pig/map->bind vector) ;; vector is the function we use to combine
            ;; the three fields - you can use anything here.
            ;; map->bind wraps the map-like operation as a mapcat-like operation
            ;; see the Serialization section here for why we do this:
            ;; http://techblog.netflix.com/2014/01/introducing-pigpen-map-reduce-for.html
          {:args '[name address phone]   ;; tell it what input fields to use
                                         ;; ('value is the default)
           :field-type-in :native})))))  ;; tell it that the input isn't serialized
```

The above code does two things: it calls our custom loader, and then transforms the data into a PigPen/Clojure friendly format.

We can now write a unit test to see what the generated script would look like:

``` clj
(deftest test-load-foo
  ;; this changes the PigPen id generator to return sequential ids (useful for tests)
  (with-redefs [pigpen.raw/pigsym (pigsym-inc)] 
    (let [command (->>
                    (load-foo "/path/to/data/") ;; here's what our new command looks like
                    ;; since we put our values into a vector, we destructure like this
                    (pig/map (fn [[name address phone]]
                               (str name address phone))))]  
      (is (= (pig/generate-script command) ;; let's test the script generation
"REGISTER my_complex_storage.jar;

REGISTER pigpen.jar;

load1 = LOAD '/path/to/data/'
    USING MyComplexStorage('name', 'address', 'phone')
    AS (name, address, phone);

DEFINE udf5 pigpen.PigPenFnDataBag('(clojure.core/require (quote [pigpen.pig]))','(pigpen.pig/exec [(pigpen.pig/pre-process :native) (pigpen.pig/map->bind vector) (pigpen.pig/map->bind (fn [[name address phone]] (str name address phone))) (pigpen.pig/post-process :frozen)])');

generate4 = FOREACH load1 GENERATE
    FLATTEN(udf5(name, address, phone)) AS value;

")))))
```
