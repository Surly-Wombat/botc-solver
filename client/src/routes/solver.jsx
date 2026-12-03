import { useState } from 'react';
import { useLocation } from 'react-router-dom';

import Button from 'react-bootstrap/Button';
import Modal from 'react-bootstrap/Modal';
import Table from 'react-bootstrap/Table';
import Spinner from 'react-bootstrap/Spinner';

import Container from 'react-bootstrap/Container';
import Row from 'react-bootstrap/Row';
import Col from 'react-bootstrap/Col';

import InfoDisplay from '../components/info-display';
import NewInfo from '../components/new-info';
import GamestateDisplay from '../components/gamestate-display';

export default function Solver() {
    const location = useLocation();

    const players = location.state.players;
    const gameID = location.state.gameID;

    const [info, setInfo] = useState([]);
    const [show, setShow] = useState(false);

    const [data, setData] = useState({});
    const [calculated, setCalculated] = useState(false);
    const [error, setError] = useState('');
    const [showSpinner, setShowSpinner] = useState(false);

    function renderInfo(info) {
        const res = [];
        info.forEach((value) => {
            res.push(<InfoDisplay id={value.id} day={value.day} summary={value.summary} onDelete={handleDelete} />);
        });
        return res;
    }

    function handleNewInfo(newInfo) {
        const temp = [...info];
        temp.push(newInfo);
        setInfo(temp);
        setShow(false);
    }

    function handleDelete(id) {
        const newInfo = [...info];
        for(let i = 0; i < newInfo.length; i++) {
            if(newInfo[i].id !== id) continue;
            newInfo.splice(i, 1);
            setInfo(newInfo);
            break;
        }
    }

    async function getGamestates() {
        setCalculated(false);
        setError('');
        setShowSpinner(true);

        try {
            const request = {
                method: 'GET',
                credentials: 'include',
                headers: {
                    "Content-Type": "application/json"
                }
            }
            const response = await fetch(`https://74.249.180.39/gamestates?gameId=${gameID}`, request);
            console.log(response);
            if(response.status == 200) {
                const responseData = await response.json();
                setData(responseData);
                setCalculated(true);
            } else {
                const error = response.text();
                setError(error || 'An error occurred while calculating gamestates.');
            }
        } catch(err) {
            console.error(`Error getting gamestates: ${err}`);
            setError('Unable to communicate with the server. Please try again.');
        } finally {
            setShowSpinner(false);
        }
    }

    return (
        <div className="ps-2" id="solver">
            <div id="previous-info">
                <Container fluid><Row><Col xs={12} md={8} lg={6}>
                <Table striped>
                    <thead>
                        <th>Day</th>
                        <th>Summary</th>
                        <th> </th>
                    </thead>
                    <tbody>{renderInfo(info)}</tbody>
                </Table>
                </Col></Row></Container>
                <Button variant="secondary" onClick={() => setShow(true)}>+ Add New Info</Button>

                <Modal show={show} onHide={() => setShow(false)} centered scrollable animation={false} size="lg" backdrop="static">
                    <Modal.Header closeButton></Modal.Header>
                    <Modal.Body><NewInfo gameID={gameID} players={players} onSubmit={handleNewInfo} /></Modal.Body>
                </Modal>
            </div>
            <hr />
            <div id="conclusions">
                <Button className="mb-2" variant="primary" onClick={getGamestates}>Calculate possible gamestates</Button><br />
                {showSpinner ? <Spinner animation="border" role="status" /> : <></>}
                <Container fluid><Row><Col id="accordion-container" xs={12} md={8} lg={6}>
                    {calculated ? <GamestateDisplay data={data} players={players} /> : <div>{error}</div>}
                </Col></Row></Container>
            </div>
        </div>
    )
}