package com.brayan.minispring.annotations;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME) //Necesita leerla con reflexion
@Target(ElementType.TYPE) //Se aplica a clases
public @interface Component {
}

