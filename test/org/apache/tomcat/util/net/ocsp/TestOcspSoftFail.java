/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.tomcat.util.net.ocsp;

import java.net.SocketException;
import java.util.Collection;

import javax.net.ssl.SSLException;
import javax.net.ssl.SSLHandshakeException;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

/*
 * Only looking to test the Tomcat (server) side configuration of soft fail.
 */
@RunWith(Parameterized.class)
public class TestOcspSoftFail extends OcspBaseTest {

    @Parameters(name = "{0} with OpenSSL trust {2}")
    public static Collection<Object[]> parameters() {
        return OcspBaseTest.parametersWithoutFfmOpenSSLTrust();
    }


    @Test
    public void testNoResponderDefaultSoftFail() throws Exception {
        // Default behaviour should be the same for all configurations and equivalent to enabled.
        doTest(false, false, ClientCertificateVerification.ENABLED, false, null);
    }


    @Test
    public void testNoResponderWithSoftFail() throws Exception {
        doTest(false, false, ClientCertificateVerification.ENABLED, false, Boolean.TRUE);
    }


    @Test(expected = SSLHandshakeException.class)
    public void testNoResponderWithoutSoftFail() throws Exception {
        try {
            doTest(false, false, ClientCertificateVerification.ENABLED, false, Boolean.FALSE);
        } catch (SocketException | SSLException e) {
            // APR or NIO2 may throw a SocketException rather than a SSLHandshakeException
            // Different Java versions may throw an SSLException rather than a SSLHandshakeException
            throw new SSLHandshakeException(e.getMessage());
        }
    }
}
