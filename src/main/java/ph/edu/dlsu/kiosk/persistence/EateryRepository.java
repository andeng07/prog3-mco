package ph.edu.dlsu.kiosk.persistence;

import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;
import ph.edu.dlsu.kiosk.model.eatery.PhoneNumber;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.sql.*;

public class EateryRepository {

    private Connection connection;

    public EateryRepository(Connection connection){
        this.connection = connection;
    }
    private final List<Eatery> eateries = new ArrayList<>();

    {
        eateries.add(
                new Eatery(
                        new Id<>(1),
                        Name.of("Kitchen City").getValue(),
                        Email.of("kitchen_city@dlsu.edu.ph").getValue(),
                        Eatery.Status.OPEN,
                        PhoneNumber.of("09273380601").getValue(),
                        Name.of("University Hall - Laguna Campus").getValue()
                )
        );
    }

    public List<Eatery> getEateries() {
        return eateries.stream().map(Eatery::new).toList();
    }

    public Optional<Eatery> getEatery(Id<Eatery, Integer> id) {
        return eateries.stream()
                .filter(it -> it.getId().equals(id))
                .map(Eatery::new)
                .findFirst();
    }

    public boolean save(Eatery eatery) {
        IntStream.range(0, eateries.size())
                .filter(it -> eateries.get(it).equals(eatery))
                .findFirst()
                .ifPresentOrElse(it -> eateries.set(it, eatery), () -> eateries.add(eatery));

        return true;
    }




    public boolean delete(Id<Eatery, Integer> id) {
        return eateries.removeIf(it -> it.getId().equals(id));
    }

    public boolean exists(Eatery eatery) {
        return eateries.stream().anyMatch(it -> it.equals(eatery));
    }


    public boolean deleteDatabase(Id<Eatery, Integer> id){
        Integer eateryId = id.getValue();
        String query = "delete from eatery where id = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            statement.setInt(1,eateryId);
            int count = statement.executeUpdate();
            return true;

        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }
    }



    public boolean saveDatabase(Eatery eatery){
        Integer id = eatery.getId().getValue();
        String name = eatery.getName().getValue();
        String email = eatery.getEmail().getValue();
        String phoneNumber = eatery.getPhoneNumber().getValue();
        String status = eatery.getStatus().name();
        String location = eatery.getLocation().getValue();

        String query =
                "insert into eatery (id, name, email, contact_number, status, location) VALUES(?, ?, ?, ?, ?, ?)" +
                        "ON DUPLICATE KEY UPDATE name = VALUES(name), email = VALUES(email),\n" +
                        "    contact_number = VALUES(contact_number), status = VALUES(status), " +
                        "location = VALUES(location)";

        try(PreparedStatement statement = connection.prepareStatement(query)){
            statement.setInt(1, id);
            statement.setString(2,name);
            statement.setString(3, email);
            statement.setString(4, phoneNumber);
            statement.setString(5, status);
            statement.setString(6, location);
            int count = statement.executeUpdate();
            System.out.println(count + " rows affected. great!");
            return true;
        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }








    }


    public Optional<Eatery> getEateryDatabase(Id<Eatery,Integer> id){
        Integer givenId = id.getValue();
        Integer resultId;
        String name;
        String email;
        String phoneNumber;
        String status;
        String location;



        String query = "select * from eatery where id = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            statement.setInt(1,givenId);
            try(ResultSet resultSet = statement.executeQuery()){
                while(resultSet.next()){
                    resultId= resultSet.getInt("id");
                    name = resultSet.getString("name");
                    email = resultSet.getString("email");
                    phoneNumber = resultSet.getString("contact_number");
                    status = resultSet.getString("status");
                    location = resultSet.getString("location");

                    Id<Eatery, Integer> idResult = new Id<>(resultId);
                    Result<Name, Name.Error> nameResult = Name.of(name);
                    Result<Email, Email.Error> emailResult = Email.of(email);
                    Result<PhoneNumber, PhoneNumber.Error> numberResult = PhoneNumber.of(phoneNumber);
                    Result<Name, Name.Error> locationResult = Name.of(location);

                    if(nameResult.isFailure() || emailResult.isFailure()
                            || numberResult.isFailure() || locationResult.isFailure()){
                        return Optional.empty();
                    }

                    Eatery eatery = new Eatery(
                            idResult,
                            nameResult.getValue(),
                            emailResult.getValue(),
                            Eatery.Status.valueOf(status),
                            numberResult.getValue(),
                            locationResult.getValue()
                    );
                    return Optional.of(eatery);







                }

            }catch(SQLException e){
                e.printStackTrace();
            }


        }catch(SQLException e){
            e.printStackTrace();
        }
        return Optional.empty();


    }
}
