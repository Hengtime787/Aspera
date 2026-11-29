package com.aspera.space

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
// all mine btw tyvm!

@Composable
        /**User Interface page for Licensing Info*/
fun License(innerPadding: Dp = 16.dp) {

    var MyState by remember { mutableStateOf("") }
    var Nashville by remember { mutableStateOf("") }
    val name = "Matthew"
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally

    ) {


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally

        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding),
            ) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding),
                    text = "CRFsuite"
                )

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding),
                )
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding),
                    text = """
                         The BSD license.

                                        Copyright (c) 2007, Naoaki Okazaki
                                        All rights reserved.

                                Redistribution and use in source and binary forms, with or without
                                        modification, are permitted provided that the following conditions are met:
                    * Redistributions of source code must retain the above copyright
                    notice, this list of conditions and the following disclaimer.
                    * Redistributions in binary form must reproduce the above copyright
                    notice, this list of conditions and the following disclaimer in the
                    documentation and/or other materials provided with the distribution.
                    * Neither the name of the Northwestern University, University of Tokyo,
                    nor the names of its contributors may be used to endorse or promote
                    products derived from this software without specific prior written
                        permission.

                        THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
                        "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
                    LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
                    A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER
                    OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
                    EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
                    PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
                    PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
                    LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
                    NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
                    SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.


                """
                )

            }


            /*
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(innerPadding),

                        text = "OPEN SOURCE LICENSES"
                    )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding),
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(innerPadding),
                        text = "CRFsuite"
                    )

                    Spacer(
                        modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding),
                    )

                            Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(innerPadding),
                                text = """
                                        The BSD license.

                                        Copyright (c) 2007, Naoaki Okazaki
                                        All rights reserved.

                                Redistribution and use in source and binary forms, with or without
                                        modification, are permitted provided that the following conditions are met:
                    * Redistributions of source code must retain the above copyright
                    notice, this list of conditions and the following disclaimer.
                    * Redistributions in binary form must reproduce the above copyright
                    notice, this list of conditions and the following disclaimer in the
                    documentation and/or other materials provided with the distribution.
                    * Neither the name of the Northwestern University, University of Tokyo,
                    nor the names of its contributors may be used to endorse or promote
                    products derived from this software without specific prior written
                        permission.

                        THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
                        "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
                    LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
                    A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER
                    OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
                    EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
                    PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
                    PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
                    LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
                    NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
                    SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.


                    """

                    )

                }


                    //StateTwin()

                    // calling it inline ish kinda equivalent now
                }*/

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally

            ) {

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(innerPadding),
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(innerPadding),
                        text = "Fasttext"
                    )

                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(innerPadding),
                    )
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(innerPadding),
                        text = """
                    MIT LICENSE:

                            MIT License

                            Copyright (c) 2016-present, Facebook, Inc.

                    Permission is hereby granted, free of charge, to any person obtaining a copy
                            of this software and associated documentation files (the "Software"), to deal
        in the Software without restriction, including without limitation the rights
        to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
        copies of the Software, and to permit persons to whom the Software is
        furnished to do so, subject to the following conditions:

        The above copyright notice and this permission notice shall be included in all
            copies or substantial portions of the Software.

    THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
        IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
        FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
        AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
        LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
        OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
                SOFTWARE.


                """
                    )

                }

            }


            //StateTwin()

            // calling it inline ish kinda equivalent now
        }
    }
}


