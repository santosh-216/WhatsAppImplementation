package com.sksolutions.WhatsappImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/whatsapp")
public class WhatsappController {

    @Autowired
    WhatsappService whatsappService;

    //If the mobile number exists in database, throw "User already exists" exception
    @PostMapping("/add_user")
    public ResponseEntity addUser(@RequestParam("name") String name,
                                  @RequestParam("mobileNo") String mobileNumber){
        try{
            String response = whatsappService.addUser(name,mobileNumber);
            return new ResponseEntity(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/add_group")
    public ResponseEntity addGroup(@RequestBody List<User> users){
        try{
            Group response = whatsappService.addGroup(users);
            return new ResponseEntity("successfully created group "+response,HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity("group doesn't meet criteria",HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/add_message")
    public ResponseEntity addMessage(@RequestBody String msg){
            int msgId = whatsappService.addMessage(msg);
            return new ResponseEntity("message content no "+msgId+" add successfully",HttpStatus.OK);
    }

    @PutMapping("/send_message/{msgId}/{mobileNumber}/{groupName}")
    public ResponseEntity sendMessage(@PathVariable int msgId,
                                      @PathVariable String mobileNumber,
                                      @PathVariable String groupName){
        try {
            String response = whatsappService.sendMessage(msgId,mobileNumber,groupName);
            return new ResponseEntity(response,HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/change_admin/{approverMobilNumber}/{userMobileNumber}/{groupName}")
    public ResponseEntity changeAdmin(@PathVariable String approverMobilNumber,
                                      @PathVariable String userMobileNumber,
                                      @PathVariable String groupName){
        try{
            String response = whatsappService.changeAdmin(approverMobilNumber,userMobileNumber,groupName);
            return new ResponseEntity(response,HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping("/remove_user/{mobileNo}")
    public ResponseEntity removeUser(@PathVariable String mobileNo){
        try{
            String response = whatsappService.removeUser(mobileNo);
            return new ResponseEntity(response,HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/find_messages")
    public ResponseEntity findMessage(@RequestParam long start,
                                      @RequestParam long end,
                                      @RequestParam int K){
        try {
            Date startDate = new Date(start);
            Date endDate = new Date(end);

            String response = whatsappService.findMessage(startDate,endDate,K);
            return new ResponseEntity(response,HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity(e.getMessage(),HttpStatus.BAD_REQUEST);
        }
    }


}
