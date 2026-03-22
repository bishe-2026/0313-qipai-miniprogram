"use strict";const t=require("./request.js");exports.getRoomById=function(e){return t.get(`/rooms/${e}`)},exports.getRoomStatus=function(){return t.get("/rooms/public/status")};
