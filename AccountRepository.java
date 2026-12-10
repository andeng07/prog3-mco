package ph.edu.dlsu.kiosk.persistence;

import lombok.NonNull;
import ph.edu.dlsu.kiosk.common.Result;
import ph.edu.dlsu.kiosk.model.account.Account;
import ph.edu.dlsu.kiosk.model.account.AccountName;
import ph.edu.dlsu.kiosk.model.account.Password;
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet;
import ph.edu.dlsu.kiosk.model.account.variant.AdminAccount;
import ph.edu.dlsu.kiosk.model.common.Email;
import ph.edu.dlsu.kiosk.model.common.Id;
import ph.edu.dlsu.kiosk.model.common.Copyable;
import ph.edu.dlsu.kiosk.model.account.variant.EateryAccount; //to get eatery_id
import ph.edu.dlsu.kiosk.model.common.Name;
import ph.edu.dlsu.kiosk.model.eatery.Eatery;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;


public class AccountRepository {

    private Connection connection;
    Statement statement;
    ResultSet resultSet;

    public AccountRepository(Connection connection){
        this.connection = connection;
    }

    private final List<Account> accounts = new ArrayList<>();

    {
        accounts.add(
                new AdminAccount(
                        new Id<>(1),
                        AccountName.of("Andrei John", null, "Sumilang").getValue(),
                        Email.of("andrei_sumilang@dlsu.edu.ph").getValue(),
                        Password.ofRaw("09273380601").getValue(),
                        PermissionSet.empty()
                )
        );
    }

    public List<Account> getAccounts() {
        return accounts.stream().map(Copyable.class::cast).map(Copyable::copy).map(Account.class::cast).toList();
    }


    public Optional<Account> getAccount(Email email) {
        return accounts.stream()
                .filter(it -> it.getEmail().equals(email))
                .findFirst();
    }




    public <T extends Account & Copyable<T>> Optional<@NonNull T> getAccount(
            Class<T> typeClass,
            Id<T, Integer> accountId
    ) {
        return accounts.stream()
                .filter(it -> it.getClass().equals(typeClass))
                .filter(it -> it.getId().equals(accountId))
                .map(typeClass::cast)
                .map(Copyable::copy)
                .findFirst();
    }

    public boolean save(Account account) {
        IntStream.range(0, accounts.size())
                .filter(it -> accounts.get(it).getId().equals(account.getId()))
                .findFirst()
                .ifPresentOrElse(it -> accounts.set(it, account), () -> accounts.add(account));

        return true;
    }


    public boolean delete(Id<Account, Integer> id) {
        return accounts.removeIf(it -> it.getId().equals(id));
    }



    public boolean exists(Account account) {
        return exists(account.getId());
    }

    public boolean exists(Id<Account, Integer> id) {
        return accounts.stream()
                .anyMatch(account -> account.getId().equals(id));
    }





    //GAWA NA NI GYAN TOH //////////////////////
    /// ///////////////////////////////////////
    /// /////


    public boolean existsDatabase(Account account){

        Integer accountId = account.getId().getValue();
        String query = "select id from account where id = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            statement.setInt(1,accountId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }
    }




    public boolean deleteDatabase(Id<Account, Integer> id){

        Integer accountId = id.getValue();
        String query = "delete from account where id = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            statement.setInt(1,accountId);
            statement.executeUpdate();

        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }

        return true;
    }

    public boolean existsDatabase(Id<Account, Integer> id){
        Integer accountId = id.getValue();
        String query = "select id from account where id = ?";
        try(PreparedStatement statement = connection.prepareStatement(query)){
            statement.setInt(1,accountId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }

    }

    public boolean saveDatabase(Account account){
        Integer id = account.getId().getValue();
        String firstName = account.getName().getFirstName().getValue();
        String middleName;

        if(account.getName().getMiddleName() != null){
            middleName = account.getName().getMiddleName().getValue();
        }else{
            middleName = null;
        }

        String lastName = account.getName().getLastName().getValue();
        String email = account.getEmail().getValue();
        Integer eateryId;
        int role;

        if(account instanceof EateryAccount eateryAccount){
            eateryId = eateryAccount.getEateryId().getValue();
            role = 0; //currnetly, im not sure what role's value is meant to be. I have thus settled with 0 for eatery account, 1 for admin.
        }else{
            eateryId = null;
            role = 1;
        }

        String password = account.getPassword().getValue();

        String query =
                "insert into account (id, first_name, middle_name, last_name, email, eatery_id,password, role) VALUES(?, ?, ?, ?, ?, ?, ?, ?)";


        try(PreparedStatement statement = connection.prepareStatement(query)){

            statement.setInt(1,id); //DDL has auto increment, but we also pass our own id. what to use?
            statement.setString(2,firstName);
            statement.setString(3,middleName);
            statement.setString(4,lastName);
            statement.setString(5,email);
            statement.setObject(6,eateryId); //object because null
            statement.setString(7,password);
            statement.setInt(8,role);
            int count = statement.executeUpdate();

            System.out.println(count + " rows updated!");

        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }

        return true;
    }

    public Optional<Account> getAccountEmailDatabase(Email email){
        String emailString = email.getValue();
        String emailQuery = "select * from account where email = ?";
        Integer id;
        String firstName;
        String middleName;
        String lastName;
        String sqlEmail;
        Integer eateryId;
        String password;
        int role;



        try(PreparedStatement statement = connection.prepareStatement(emailQuery)){
            statement.setString(1,emailString);
            try(ResultSet resultSet = statement.executeQuery()){

                while(resultSet.next()) {
                    id = resultSet.getInt("id");
                    firstName = resultSet.getString("first_name");
                    middleName = resultSet.getString("middle_name");
                    lastName = resultSet.getString("last_name");
                    sqlEmail = resultSet.getString("email");

                    if (resultSet.getInt("eatery_id") == 0) {
                        eateryId = null;
                    } else {
                        eateryId = resultSet.getInt("eatery_id");
                    }


                    password = resultSet.getString("password");
                    role = resultSet.getInt("role");

                    //id
                    Id<Account, Integer> accountId = new Id<>(id);

                    //Parse AccountName
                    Result<AccountName, Name.Error> nameResult = AccountName.of(firstName, middleName, lastName);
                    Result<Email, Email.Error> emailResult = Email.of(sqlEmail);
                    Password accountPassword = Password.ofHashed(password); //why do i not need result here like the last ones ^

                    if (nameResult.isFailure() || emailResult.isFailure()) {
                        return Optional.empty();
                    }

                    AccountName accountName = nameResult.getValue();
                    Email accountEmail = emailResult.getValue();

                    if(role ==1){
                        AdminAccount adminAcc =new AdminAccount(accountId,accountName,accountEmail,accountPassword,PermissionSet.empty()); //empty permission muna
                        return Optional.of(adminAcc);

                    }
                    if(role ==0){
                        Id<Eatery, Integer> accountEateryId = new Id<>(eateryId);
                        EateryAccount eatAcc  = new EateryAccount(accountId,accountEateryId,accountName,accountEmail,accountPassword,PermissionSet.empty()); //diko alam permission
                        return Optional.of(eatAcc);

                    }
                }
            }







        }catch(SQLException e){
            e.printStackTrace();

        }
        return Optional.empty();



    }

    //i just use this to test




//    public static void main(String[] args) {
//        String url = "jdbc:mysql://localhost:3306/kiosk";
//        String user = "root";
//        String password = "12537276";
//
//        try (Connection conn = DriverManager.getConnection(url, user, password)) {
//            AccountRepository repo = new AccountRepository(conn);
//
//
////            Account sampleAccount = repo.getAccounts().getFirst();
////
////            boolean saved = repo.saveDatabase(sampleAccount);
////            System.out.println("Saved to DB: " + saved);
//
//
//            Id<Account,Integer> id = new Id<>(1);
//           boolean deleted = repo.deleteDatabase(id);
//           System.out.println("Deleted to DB: " + deleted);
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//    }









}
