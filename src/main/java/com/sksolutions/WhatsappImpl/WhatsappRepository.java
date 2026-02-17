package com.sksolutions.WhatsappImpl;

import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class WhatsappRepository {
    // mobileNumber user
    HashMap<String,User> userDb = new HashMap<>();
    HashMap<Group, List<User>> groupUserMap = new HashMap<>();
    HashMap<User,Group> adminMap = new HashMap<>();
    //msg id - msg
    HashMap<Integer, Message> messageDb = new HashMap<>();
    HashMap<Group, List<Message>> groupMessageMap = new HashMap<>();
    HashMap<Message,User> senderMap = new HashMap<>();
    int customGroupCount = 0;
    int messageId = 0;


    public String addUser(String name,String mobileNo){
        if(userDb.containsKey(mobileNo)){
            throw new RuntimeException("mobile number already existed");
        }
        userDb.put(mobileNo,new User(name,mobileNo));
        return "user added successfully";
    }

    public Group addGroup(List<User> users){

        List<User> realUsers = new ArrayList<>();

        for(User user : users){

            if(!userDb.containsKey(user.getMobileNumber())){
                throw new RuntimeException(user.getName()+" is not found");
            }

            User actualUser = userDb.get(user.getMobileNumber());

            if(realUsers.contains(actualUser)){
                throw new RuntimeException("Duplicate users not allowed");
            }

            realUsers.add(actualUser);
        }

        Group group;
        if(realUsers.size() < 2){
            throw new RuntimeException("user size is less than 2");
        }
        else if(realUsers.size() == 2){
            String groupName = realUsers.get(1).getName();
            String adminName = realUsers.get(0).getName();
            group = new Group(groupName,2);
            groupUserMap.put(group,realUsers);
        }
        else{
            customGroupCount +=1;
            group = new Group("Group "+customGroupCount,realUsers.size());
            groupUserMap.put(group,realUsers);
        }
        adminMap.put(realUsers.get(0),group);
        return group;
    }

    public int addMessage(String msg){
        messageId+=1;
        Message message = new Message(messageId,msg);
        messageDb.put(messageId,message);
        return messageId;
    }

    public String sendMessage(int msgId, String mobileNumber, String groupName){
        boolean groupNameChecker = false;
        Group groupToAdd = null;
        for(Group group : groupUserMap.keySet()){
            if(group.getName().equals(groupName)){
                groupNameChecker = true;
                groupToAdd = group;
                break;
            }
        }
        if(!groupNameChecker){
            throw new RuntimeException("Group does not exist");
        }

        // check if the person in  that particular group or not
        boolean userChecker = false;
        User sender = null;
        for(User user : groupUserMap.get(groupToAdd)){
            if(user.getMobileNumber().equals(mobileNumber)){
                userChecker = true;
                sender = user;
                break;
            }
        }

        if(!userChecker){
            throw new RuntimeException("You are not allowed to send message");
        }

        if(!messageDb.containsKey(msgId)){
            throw new RuntimeException("Invalid message id");
        }
        Message message = messageDb.get(msgId);
        senderMap.put(message,sender);
        List<Message> list = groupMessageMap.getOrDefault(groupToAdd,new ArrayList<>());
        list.add(message);
        groupMessageMap.put(groupToAdd,list);
        return "the message is sent successfully the message in the group : "+list.size();
    }

    public String changeAdmin(String approverMobilNumber,String userMobileNumber,String groupName) {

        boolean groupNameChecker = false;
        Group groupToChangeAdmin = null;
        for (Group group : groupUserMap.keySet()) {
            if (group.getName().equals(groupName)) {
                groupNameChecker = true;
                groupToChangeAdmin = group;
                break;
            }
        }
        if (!groupNameChecker) {
            throw new RuntimeException("Group does not exist");
        }

        //check the approver is the admin or not
        boolean adminChecker = false;
        User approver = null;
        for (User user : adminMap.keySet()) {
            if (user.getMobileNumber().equals(approverMobilNumber)) {
                adminChecker = true;
                approver = user;
                break;
            }
        }
        if (!adminChecker) {
            throw new RuntimeException("Approver does not have rights");
        }
        if(approver!=null && adminMap.get(approver) != groupToChangeAdmin){
            throw new RuntimeException("Approver does not have rights");
        }

        //check the user mobile is the user in that group or not
        List<User> list = groupUserMap.get(groupToChangeAdmin);
        User toAddAsAdmin = null;
        boolean userChecker = false;
        for (User user : list) {
            if (user.getMobileNumber().equals(userMobileNumber)) {
                userChecker = true;
                toAddAsAdmin = user;
                break;
            }
        }

        if (!userChecker) {
            throw new RuntimeException("User is not a participant");
        }

        adminMap.remove(approver);
        adminMap.put(toAddAsAdmin, groupToChangeAdmin);
        return "the admin right  are transferred from +"+approver+" to "+toAddAsAdmin+" successfully";
    }

    public String removeUser(String mobileNo){
        if(!userDb.containsKey(mobileNo)){
            throw new RuntimeException("User not found");
        }

        boolean mobileNoChecker = false;
        User removeUser = null;
        Group usersGroup = null;
        for(Group group : groupUserMap.keySet()){
            List<User> list = groupUserMap.get(group);
            for(User user : list){
                if(user.getMobileNumber().equals(mobileNo)){
                    mobileNoChecker = true;
                    removeUser = user;
                    usersGroup = group;
                }
            }
        }
        if(!mobileNoChecker){
            throw new RuntimeException("User not found in any group");
        }
        if(adminMap.containsKey(removeUser)){
            throw new RuntimeException("Cannot remove admin");
        }
        Set<Integer> messageIds = new HashSet<>();

        Iterator<Map.Entry<Message, User>> iterator = senderMap.entrySet().iterator();

        while(iterator.hasNext()){
            Map.Entry<Message, User> entry = iterator.next();

            if(entry.getValue().getMobileNumber().equals(mobileNo)){
                messageIds.add(entry.getKey().getId());
                iterator.remove();
            }
        }

        Iterator<Integer> mapIterator = messageDb.keySet().iterator();

        while(mapIterator.hasNext()){
            Integer msgId = mapIterator.next();
            if(messageIds.contains(msgId)){
                mapIterator.remove();
            }
        }


        List<Message> messageList = groupMessageMap.getOrDefault(usersGroup, new ArrayList<>());
        Iterator<Message> listIterator = messageList.iterator();

        while(listIterator.hasNext()){
            Message msg = listIterator.next();
            if(messageIds.contains(msg.getId())){
                listIterator.remove();
            }
        }
        groupMessageMap.put(usersGroup,messageList);
        groupUserMap.get(usersGroup).remove(removeUser);
        usersGroup.setNumberOfParticipants(groupUserMap.get(usersGroup).size());
        return "user is removed successfully, the updated number of users in the group :"+
        groupUserMap.get(usersGroup).size()+" the updated number of messages in group :"+
                groupMessageMap.get(usersGroup).size()+"+ the updated number of overall messages :"+messageDb.size();
    }

    public String findMessage(Date start, Date end, int K) {

        List<Message> filteredMessages = new ArrayList<>();

        //Filter messages between start and end (excluding)
        for(Message message : messageDb.values()){

            if(message.getTimestamp().after(start)
                    && message.getTimestamp().before(end)){

                filteredMessages.add(message);
            }
        }

        // Check if K is valid
        if(filteredMessages.size() < K){
            throw new RuntimeException("K is greater than the number of messages");
        }

        // Sort by timestamp (latest first)
        filteredMessages.sort((m1, m2) ->
                m2.getTimestamp().compareTo(m1.getTimestamp()));

        // Return Kth latest message content
        return filteredMessages.get(K - 1).getContent();
    }


    }