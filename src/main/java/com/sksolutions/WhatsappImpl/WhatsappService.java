package com.sksolutions.WhatsappImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Date;
import java.util.List;

@Service
public class WhatsappService {
    @Autowired
    WhatsappRepository whatsappRepository;

    public String addUser(String name,String mobileNo){
        return whatsappRepository.addUser(name,mobileNo);
    }

    public Group addGroup(List<User> users){
        return whatsappRepository.addGroup(users);
    }
    public int addMessage( String msg){
        return whatsappRepository.addMessage(msg);
    }

    public String sendMessage(int msgId, String mobileNumber, String groupName){
        return whatsappRepository.sendMessage(msgId,mobileNumber,groupName);
    }

    public String changeAdmin(String approverMobilNumber,String userMobileNumber,String groupName){
        return whatsappRepository.changeAdmin(approverMobilNumber,userMobileNumber,groupName);
    }

    public String removeUser(String mobileNo){
        return whatsappRepository.removeUser(mobileNo);
    }
    public String findMessage(Date start, Date end, int K){
        return whatsappRepository.findMessage(start, end, K);
    }
}
