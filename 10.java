# Create simulator and trace files
set ns [new Simulator]
set tracefile [open dos_output.tr w]
$ns trace-all $tracefile
set namfile [open dos_output.nam w]
$ns namtrace-all $namfile

proc finish {} {
    global ns tracefile namfile
    $ns flush-trace
    close $tracefile
    close $namfile
    exec nam dos_output.nam &
    exit 0
}

# Create nodes
set n0 [$ns node] ;# Normal source
set n1 [$ns node] ;# DoS attacker
set n2 [$ns node] ;# Router
set n3 [$ns node] ;# Victim server

$n0 color blue
$n1 color red
$n3 color green

# Links and bottleneck
$ns duplex-link $n0 $n2 10Mb 10ms DropTail
$ns duplex-link $n1 $n2 10Mb 10ms DropTail
$ns duplex-link $n2 $n3 1Mb 20ms DropTail
$ns queue-limit $n2 $n3 20

# Normal traffic: node 0 to node 3
set udp0 [new Agent/UDP]
$udp0 set class_ 1
$ns attach-agent $n0 $udp0

set null0 [new Agent/Null]
$ns attach-agent $n3 $null0
$ns connect $udp0 $null0

set cbr0 [new Application/Traffic/CBR]
$cbr0 set packetSize_ 1000
$cbr0 set interval_ 0.01
$cbr0 attach-agent $udp0

# DoS traffic: node 1 to node 3
set udp1 [new Agent/UDP]
$udp1 set class_ 2
$ns attach-agent $n1 $udp1

set null1 [new Agent/Null]
$ns attach-agent $n3 $null1
$ns connect $udp1 $null1

set cbr1 [new Application/Traffic/CBR]
$cbr1 set packetSize_ 1000
$cbr1 set interval_ 0.0005
$cbr1 attach-agent $udp1

# Schedule traffic
$ns at 0.5 "$cbr0 start"
$ns at 4.5 "$cbr0 stop"
$ns at 1.5 "$cbr1 start"
$ns at 3.5 "$cbr1 stop"
$ns at 5.0 "finish"

$ns run

BEGIN {
    recvdSize = 0
    startTime = 1e6
    endTime = 0
    sentPackets = 0
    recvdPackets = 0
    droppedPackets = 0
    totalDelay = 0
}

{
    event = $1
    time = $2
    node_id = $3
    pkt_type = $5
    pkt_size = $6
    flow_id = $8
    pkt_id = $11

    # Analyze only normal CBR flow (flow ID 1)
    if (pkt_type == "cbr" && flow_id == 1) {
        if (event == "+" && node_id == 0) {
            sentTime[pkt_id] = time
            sentPackets++
        }

        if (event == "r" && node_id == 3) {
            recvdPackets++
            recvdSize += pkt_size

            if (time < startTime)
                startTime = time

            if (time > endTime)
                endTime = time

            if (pkt_id in sentTime)
                totalDelay += time - sentTime[pkt_id]
        }

        if (event == "d")
            droppedPackets++
    }
}

END {
    duration = endTime - startTime

    throughput = (duration > 0) ? (recvdSize * 8) / (duration * 1000) : 0
    avgDelay = (recvdPackets > 0) ? (totalDelay / recvdPackets) * 1000 : 0
    packetLoss = (sentPackets > 0) ? (droppedPackets / sentPackets) * 100 : 0

    print "\n================ SIMULATION RESULTS ================"
    print "Sent Packets (Normal Traffic) : " sentPackets
    print "Received Packets              : " recvdPackets
    print "Dropped Packets               : " droppedPackets
    print "Packet Loss Rate (%)          : " packetLoss "%"
    print "Average End-to-End Delay      : " avgDelay " ms"
    print "Throughput                    : " throughput " Kbps"
    print "===================================================="
}
