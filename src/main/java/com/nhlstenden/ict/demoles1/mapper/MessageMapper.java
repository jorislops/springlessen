package com.nhlstenden.ict.demoles1.mapper;

import com.nhlstenden.ict.demoles1.dto.MessageResponse;
import com.nhlstenden.ict.demoles1.model.Message;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MessageMapper {

    MessageResponse toMessageResponse(Message message);

    List<MessageResponse> toMessageResponses(List<Message> messages);
}
