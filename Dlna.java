package org.example.homeplay.cinema.dlna;
import java.net.*;
import java.io.*;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

final class Dlna {
 static final String PC="192.0.2.10";
 static final String SERVICE="urn:schemas-upnp-org:service:ContentDirectory:";
 static final class Movie {String name,url,cover="",sub="",id; long modified;}
 final Map<String,Movie> items=new LinkedHashMap<>();
 final Deque<String[]> queue=new ArrayDeque<>();
 final Set<String> visited=new HashSet<>();
 String location,service; URL control;
 static String safe(URL base,String path)throws IOException{
  URL url=new URL(base,path);
  if(!url.getProtocol().equals("http")||!PC.equals(url.getHost())||url.getUserInfo()!=null)throw new IOException("Origem externa");
  return url.toString();
 }
 static String location(String response)throws IOException{
  for(String line:response.split("\r?\n"))if(line.regionMatches(true,0,"location:",0,9))return safe(null,line.substring(9).trim());
  throw new IOException("SSDP sem LOCATION");
 }
 static String discover()throws Exception{
  byte[] query=("M-SEARCH * HTTP/1.1\r\nHOST: 239.255.255.250:1900\r\nMAN: \"ssdp:discover\"\r\nMX: 2\r\nST: urn:schemas-upnp-org:device:MediaServer:1\r\n\r\n").getBytes("US-ASCII");
  try(DatagramSocket socket=new DatagramSocket()){
   socket.setSoTimeout(600);
   for(int attempt=0;attempt<2;attempt++){
    socket.send(new DatagramPacket(query,query.length,InetAddress.getByName("239.255.255.250"),1900));
    long end=System.nanoTime()+2400000000L;
    while(System.nanoTime()<end){DatagramPacket p=new DatagramPacket(new byte[8192],8192);
     try{socket.receive(p);if(PC.equals(p.getAddress().getHostAddress()))return location(new String(p.getData(),0,p.getLength(),"UTF-8"));}catch(SocketTimeoutException ignored){}
    }
   }
   throw new IOException("Sem anúncio DLNA do PC");
  }
 }
 static Element xml(String s)throws Exception{
  if(s.contains("<!DOCTYPE")||s.contains("<!ENTITY")||s.indexOf(0)>=0)throw new IOException("DTD");
  DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();f.setNamespaceAware(true);f.setExpandEntityReferences(false);
  javax.xml.parsers.DocumentBuilder b=f.newDocumentBuilder();b.setEntityResolver((a,c)->{throw new IOException("Entidade externa");});
  return b.parse(new InputSource(new StringReader(s))).getDocumentElement();
 }
 static String text(Element e,String tag){Node n=e.getElementsByTagNameNS("*",tag).item(0);return n==null?"":n.getTextContent().trim();}
 static byte[] request(String address,String action,String body)throws Exception{
  HttpURLConnection c=(HttpURLConnection)new URL(safe(null,address)).openConnection(Proxy.NO_PROXY);
  c.setConnectTimeout(3000);c.setReadTimeout(6500);c.setInstanceFollowRedirects(false);
  try{
   if(body!=null){c.setDoOutput(true);c.setRequestMethod("POST");c.setRequestProperty("Content-Type","text/xml; charset=utf-8");c.setRequestProperty("SOAPACTION","\""+action+"\"");try(OutputStream o=c.getOutputStream()){o.write(body.getBytes("UTF-8"));}}
   if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());
   try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
    byte[] buf=new byte[16384];int n;while((n=in.read(buf))!=-1){if(out.size()+n>4194304)throw new IOException("Tamanho");out.write(buf,0,n);}return out.toByteArray();}
  }finally{c.disconnect();}
 }
 void connect(String loc)throws Exception{
  location=safe(null,loc);Element desc=xml(new String(request(location,null,null),"UTF-8"));URL base=new URL(location);
  if(!text(desc,"URLBase").isEmpty())base=new URL(safe(base,text(desc,"URLBase")));
  NodeList services=desc.getElementsByTagNameNS("*","service");
  for(int i=0;i<services.getLength();i++){Element e=(Element)services.item(i);String type=text(e,"serviceType");
   if(type.matches(SERVICE+"[0-9]+")){service=type;control=new URL(safe(base,text(e,"controlURL")));return;}}
  throw new IOException("ContentDirectory ausente");
 }
 void parse(String didl,URL base,boolean inside)throws Exception{
  NodeList nodes=xml(didl).getChildNodes();
  for(int i=0;i<nodes.getLength();i++){
   if(!(nodes.item(i) instanceof Element))continue;Element e=(Element)nodes.item(i);
   String title=text(e,"title"),id=e.getAttribute("id");
   if("container".equals(e.getLocalName())){
    boolean folder=inside||title.equalsIgnoreCase("HomePlay");
    if(folder||title.matches("(?iu).*(vídeo|video|pasta|folder|diretório|directory).*"))queue.add(new String[]{id,folder?"1":"0"});
    continue;
   }
   if(!"item".equals(e.getLocalName()))continue;
   Movie m=new Movie();m.name=title;m.id=id;NodeList res=e.getElementsByTagNameNS("*","res");
   for(int j=0;j<res.getLength();j++){
    Element r=(Element)res.item(j);String type=r.getAttribute("protocolInfo").toLowerCase(Locale.ROOT);String url=r.getTextContent().trim();
    if(!type.startsWith("http-get:"))continue;
    if(type.contains(":video/")&&!type.contains("dlna.org_ci=1")){
     String[] local=Library.files.get(r.getAttribute("size"));if(local==null&&!inside)continue;
     if(local!=null){m.id=local[0];m.name=local[1];m.modified=Long.parseLong(local[2]);}
     m.url=safe(base,url);break;
    }
   }
   if(m.url==null)continue;
   String cover=text(e,"albumArtURI"),sub=text(e,"CaptionInfoEx");
   try{if(!cover.isEmpty())m.cover=safe(base,cover);if(!sub.isEmpty())m.sub=safe(base,sub);}catch(IOException ignored){}
   if(!items.containsKey(m.id))items.put(m.id,m);
  }
 }
 void browse()throws Exception{
  queue.add(new String[]{"0","0"});int pages=0;
  while(!queue.isEmpty()){
   String[] q=queue.remove();if(!visited.add(q[0]))continue;
   String id=q[0].replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");int start=0;
   while(true){if(++pages>160||Thread.currentThread().isInterrupted())throw new IOException("Limite da consulta");
    String body="<?xml version=\"1.0\" encoding=\"utf-8\"?><s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\" s:encodingStyle=\"http://schemas.xmlsoap.org/soap/encoding/\"><s:Body><u:Browse xmlns:u=\""+service+"\"><ObjectID>"+id+"</ObjectID><BrowseFlag>BrowseDirectChildren</BrowseFlag><Filter>*</Filter><StartingIndex>"+start+"</StartingIndex><RequestedCount>64</RequestedCount><SortCriteria></SortCriteria></u:Browse></s:Body></s:Envelope>";
    Element e=xml(new String(request(control.toString(),service+"#Browse",body),"UTF-8"));int n=Integer.parseInt(text(e,"NumberReturned"));if(n==0)break;
    parse(text(e,"Result"),control,q[1].equals("1"));start+=n;if(start>=Integer.parseInt(text(e,"TotalMatches")))break;
   }
  }
 }
 void load(String cached)throws Exception{
  try{if(cached.isEmpty())throw new IOException();connect(cached);}catch(Exception old){connect(discover());}browse();
 }
}
