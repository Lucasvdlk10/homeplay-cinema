package org.example.homeplay.cinema.dlna;
import java.net.*;
public class DlnaTest {
 public static void main(String[] a)throws Exception{
 String h="http://192.0.2.10:10243/";
 assert Dlna.safe(new URL(h),"/a").equals(h+"a");
 for(String url:new String[]{"http://192.0.2.11/", "file:///x","http://localhost/"})try{Dlna.safe(new URL(h),url);throw new AssertionError();}catch(java.io.IOException ok){}
 String x="<DIDL-Lite xmlns:dc='urn:dc' xmlns:upnp='urn:upnp'><item id='3'><dc:title>A &amp; B</dc:title><upnp:class>object.item.videoItem</upnp:class><res protocolInfo='http-get:*:video/mp4:*' size='500'>/one</res></item><item id='4'><res protocolInfo='http-get:*:audio/wav:*'>/two</res></item></DIDL-Lite>";
 Dlna d=new Dlna();d.parse(x,new URL(h),true);d.parse(x,new URL(h),true);assert d.items.size()==1;assert d.items.get("3").name.equals("A & B");assert d.items.get("3").url.equals(h+"one");
 try{Dlna.xml("<!DOCTYPE a><a/>");throw new AssertionError();}catch(java.io.IOException ok){}
 assert Dlna.location("HTTP/1.1 200 OK\r\nLOCATION: "+h+"desc\r\n").equals(h+"desc");
 System.out.println("DLNA parse, scope, duplicates and XML: OK");
 }}