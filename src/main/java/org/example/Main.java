package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        System.out.println("---------------------------------------------");
        System.out.println("Primera parte del ejercicio insertar etapas");
        String sql = "SELECT MAX(NUMERO) AS max_numero FROM ETAPA";
        int numeroEtapa = 0;
        Scanner sc = new Scanner(System.in);
        //Pedimos los datos de la etapa
        System.out.println("Dime el origen de la etapa: ");
        String origen = sc.nextLine();
        System.out.println("Dime el destino de la etapa: ");
        String destino = sc.nextLine();
        System.out.println("Dime la distancia de la etapa: ");
        int distancia = sc.nextInt();
        sc.nextLine();
        System.out.println("Dime la fecha de la etapa(YYYY-MM-DD): ");
        String fecha = sc.nextLine();
        //Creamos la lista para usarla para cuando insertemos los ciclistas
        List<Integer> lista=new ArrayList<>();
        //Creamos esta orden sql para utilizarla para meter a los ciclistas en la lista
        String sqlCiclista="SELECT ID_CICLISTA FROM CICLISTA";

        try (Connection conn = DriverManager.getConnection(
                DBConfig.getUrl(),
                DBConfig.getUser(),
                DBConfig.getPassword())) {

            conn.setAutoCommit(false);
            //Creamos el try y el resultset que utilizaremos para ejecutar nuestra primera orden sql
            try {
                try (ResultSet rs = conn.createStatement().executeQuery(sql)) {
                    //Ponemos esto para que ponga el id maximo +1 a la etapa que queramos insertar automáticamente
                    if (rs.next()) {
                        numeroEtapa = rs.getInt("max_numero") + 1;
                    }
                }

                //Insertamos los datos en la etapa
                try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO etapa(numero,origen,destino,distancia_km,fecha) VALUES (?,?,?,?,?)")) {
                    stmt.setInt(1, numeroEtapa);
                    stmt.setString(2, origen);
                    stmt.setString(3, destino);
                    stmt.setInt(4, distancia);
                    stmt.setDate(5, java.sql.Date.valueOf(fecha));
                    stmt.executeUpdate();
                }
                System.out.println("---------------------------------------------");
                System.out.println("Segunda parte del ejercicio insertar ciclistas con posiciones aleatorias");
                try(Statement stmt = conn.createStatement()) {
                    //Ejecutamos nuestra sqlCiclista para conseguir todos los datos de idCiclista
                    ResultSet rs = stmt.executeQuery(sqlCiclista);
                    //Creamos el resultSet y añadimos todos los ids a la lista
                    while (rs.next()) {
                        lista.add(rs.getInt("ID_CICLISTA"));
                    }
                    //Con collection.shuffle randomizamos los contenidos de la lista
                    Collections.shuffle(lista);

                }
                //Creamos nuestro segundo preparedStatement donde insertaremos los datos ne participacion
                try(PreparedStatement prtmt=conn.prepareStatement("INSERT INTO participacion (NUMERO_ETAPA, ID_CICLISTA, POSICION, PUNTOS) VALUES (?, ?, ?, ?)")){
                    for (int i = 0; i < lista.size(); i++) {
                        int posicion=i+1;
                        int puntos;

                        //Creamos este if para poner la logica de los puntos
                        if (posicion == 1) {
                            puntos = 100;
                        } else if (posicion == 2) {
                            puntos = 90;
                        } else if (posicion == 3) {
                            puntos = 80;
                        } else if (posicion == 4) {
                            puntos = 70;
                        } else if (posicion == 5) {
                            puntos = 60;
                        } else {
                            puntos = 0;
                        }
                        //Ponemos los valores a nuestra query
                        prtmt.setInt(1, numeroEtapa);
                        prtmt.setInt(2, lista.get(i));
                        prtmt.setInt(3, posicion);
                        prtmt.setInt(4, puntos);

                        prtmt.executeUpdate();


                    }
                    //Hacemos commit
                    conn.commit();
                    System.out.println("El numero de la nueva etapa es "+numeroEtapa);
                    System.out.println("La fecha de la nueva etapa es "+fecha);
                    System.out.println("Los ciclistas que se han añadido son "+lista.size());
                }

            } catch (SQLException e) {
                //Hacemos rollback por si ha habido algún error
                conn.rollback();
                throw new RuntimeException(e);
            } finally {
                //Ponemos despues que vuelva el setAutoCommit a true
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}