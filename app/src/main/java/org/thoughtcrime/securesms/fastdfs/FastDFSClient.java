/*
 * Copyright 2024 Signal Messenger, LLC
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package org.thoughtcrime.securesms.fastdfs;

import org.csource.common.MyException;
import org.csource.fastdfs.ClientGlobal;
import org.csource.fastdfs.StorageClient;
import org.csource.fastdfs.StorageClient1;
import org.csource.fastdfs.StorageServer;
import org.csource.fastdfs.TrackerClient;
import org.csource.fastdfs.TrackerGroup;
import org.csource.fastdfs.TrackerServer;
import org.csource.fastdfs.pool.Connection;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import android.content.Context;
import android.content.res.AssetManager;
import android.os.Build;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;


public class FastDFSClient {

//  private TrackerClient trackerClient ;
//  private TrackerServer trackerServer;
//  private StorageServer storageServer;
//  private StorageClient storageClient;
  private static FastDFSClient mFastDFSClient;
  private static TrackerClient trackerClient;
  private static Connection    trackerServer;
  private static StorageServer storageServer;
  private static StorageClient  storageClient;
  private static StorageClient1 storageClient1;
//  private FastDFSClient() {  }

  public byte[] toByteArray(InputStream inputStream) throws IOException {
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    int                   nRead;
    byte[] data = new byte[16384]; // 16KB buffer

    while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
      buffer.write(data, 0, nRead);
    }

    buffer.flush();
    return buffer.toByteArray();
  }

  public InputStream byteArrayToInputStream(byte[] byteArray) {
    return new ByteArrayInputStream(byteArray);
  }

  public String loadConfig(Context context, String fileName) {
    StringBuilder content = new StringBuilder();

    try (InputStream is = context.getAssets().open(fileName);
         BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
      String line;
      while ((line = reader.readLine()) != null) {
        content.append(line).append("\n");
      }
    } catch (IOException e) {
      e.printStackTrace();
    }

    return content.toString();
  }

  public String FastdfsUploadService(byte[] fileBuffer, Context context) throws Exception {

//
    try {
//      String configContent = loadConfig(context, "fdfs_client.conf");
//      System.out.println("fdfs_client Config content:" + configContent);
//
//      try (InputStream is = context.getAssets().open("fdfs_client.conf")) {
//        Path tempFile = null;
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//          tempFile = Files.createTempFile("fdfs_client", ".conf");
//        }
//
//        // 将 InputStream 的内容复制到临时文件
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !Files.exists(tempFile)) {
//          System.out.println("==创建临时文件==");
//          try (OutputStream out = new FileOutputStream(tempFile.toFile())) {
//            byte[] buffer = new byte[1024];
//            int bytesRead;
//            while ((bytesRead = is.read(buffer)) != -1) {
//              out.write(buffer, 0, bytesRead);
//            }
//          }
//        }

        // 使用 ClientGlobal 加载临时文件
//        ClientGlobal.init(tempFile.toString());

//        ClientGlobal.initByProperties();

        // 删除临时文件
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//          Files.delete(tempFile);
//        }

//      AssetManager assetManager = context.getAssets();
//      try (InputStream is = assetManager.open("fdfs.conf")) {
//        ClientGlobal.init(is);
//        Properties
//        ClientGlobal.initByProperties();
//      } catch (IOException | MyException e) {
//        e.printStackTrace();
//      }
//      } catch (IOException | MyException e) {
//        e.printStackTrace();
//      }

//    try {
//      String trackerServers = "124.232.156.201:22122";
//
//      ClientGlobal.initByTrackers(trackerServers);
//      ClientGlobal.setG_connect_timeout(5000); // 连接超时时间
//      ClientGlobal.setG_network_timeout(60000); // 网络超时时间
//      ClientGlobal.setG_charset("UTF-8"); // 字符编码
//      ClientGlobal.setG_tracker_http_port(8888);
////      ClientGlobal.setG
//    } catch (IOException | MyException e) {
//        e.printStackTrace();
//      }
      Properties props = new Properties();
      props.put(ClientGlobal.PROP_KEY_TRACKER_SERVERS, "124.232.156.201:22122");
      ClientGlobal.initByProperties(props);
      System.out.println("ClientGlobal.configInfo(): " + ClientGlobal.configInfo());


//      ClientGlobal.init("fdfs_client.conf");
      System.out.println("network_timeout=" + ClientGlobal.g_network_timeout + "ms");
      System.out.println("charset=" + ClientGlobal.g_charset);
      TrackerClient tracker = new TrackerClient();
      TrackerServer trackerServer = tracker.getTrackerServer();

    if (trackerServer == null) {
      System.out.println("getTrackerServer failed, error code: " + tracker.getErrorCode());
      return null;
    }

      StorageServer storageServer = new StorageServer("124.232.156.201", 23000, -1);
      StorageClient storageClient = new StorageClient(trackerServer, storageServer);

      String[] uploadResults = storageClient.upload_file(fileBuffer, "", null);

      if (uploadResults == null) {
        System.out.println("Upload file failed. Error code: " + storageClient.getErrorCode());
        return null;
      } else {
        String groupName = uploadResults[0];
        String remoteFileName = uploadResults[1];
        System.out.println("Upload file successfully. Group name: " + groupName + ", Remote file name: " + remoteFileName);
        String retstr;

        retstr = groupName + '/' + remoteFileName;
        return retstr;
      }
    } catch (IOException | MyException e) {
      e.printStackTrace();
    }


    return null;
  }


  public InputStream FastdfsDownloadService(String groupName, String fileId, Context context) throws Exception {
    try {
//      String configContent = loadConfig(context, "fdfs_client.conf");
//      System.out.println("fdfs_client Config content:" + configContent);
//
//      try (InputStream is = context.getAssets().open("fdfs_client.conf")) {
//        Path tempFile = null;
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//          tempFile = Files.createTempFile("fdfs_client", ".conf");
//        }
//
//        // 将 InputStream 的内容复制到临时文件
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//          try (OutputStream out = new FileOutputStream(tempFile.toFile())) {
//            byte[] buffer = new byte[1024];
//            int bytesRead;
//            while ((bytesRead = is.read(buffer)) != -1) {
//              out.write(buffer, 0, bytesRead);
//            }
//          }
//        }
//
//        // 使用 ClientGlobal 加载临时文件
//        ClientGlobal.init(tempFile.toString());
//
//        // 删除临时文件
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//          Files.delete(tempFile);
//        }
//      } catch (IOException | MyException e) {
//        e.printStackTrace();
//      }

      Properties props = new Properties();
      props.put(ClientGlobal.PROP_KEY_TRACKER_SERVERS, "124.232.156.201:22122");
      ClientGlobal.initByProperties(props);
      System.out.println("ClientGlobal.configInfo(): " + ClientGlobal.configInfo());

      System.out.println("network_timeout=" + ClientGlobal.g_network_timeout + "ms");
      System.out.println("charset=" + ClientGlobal.g_charset);
      TrackerClient tracker = new TrackerClient();
      TrackerServer trackerServer = tracker.getTrackerServer();
      StorageServer storageServer = new StorageServer("124.232.156.201", 23000, -1);
      StorageClient storageClient = new StorageClient(trackerServer, storageServer);

//      String groupName = "group1";
//      String fileID = "M00/00/00/fwAAAWZhbjaAWO5CABR3YpR--Bg3407663";

      byte[] result = storageClient.download_file(groupName, fileId);
      System.out.println("download result is: " + result.length);

      InputStream inputStream = byteArrayToInputStream(result);
      return inputStream;
    } catch (IOException | MyException e) {
      e.printStackTrace();
    }


    return null;
  }


}
